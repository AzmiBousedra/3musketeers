package appointmenttracking.persistence;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Data Mapper base: one concrete mapper per persistent class. The identity map
// guarantees one in-memory object per row, so mappers that load the same row
// (e.g. an appointment's patient) share the instance the lists already hold.
public abstract class AbstractMapper<T> {

	protected Map<Integer, T> identityMap = new HashMap<>();
	protected DatabaseConnection db;

	protected AbstractMapper(DatabaseConnection db) {
		this.db = db;
	}

	public T find(int id) {
		T cached = identityMap.get(id);
		if (cached != null) {
			return cached;
		}
		List<T> found = query(selectSql() + " WHERE " + idColumn() + " = ?", id);
		return found.isEmpty() ? null : found.get(0);
	}

	public List<T> findAll() {
		return query(selectSql() + " ORDER BY " + idColumn());
	}

	public void insert(T obj) {
		inTransaction(() -> doInsert(obj));
		identityMap.put(idOf(obj), obj);
	}

	public void update(T obj) {
		inTransaction(() -> doUpdate(obj));
	}

	public void delete(T obj) {
		inTransaction(() -> execute("DELETE FROM " + tableName() + " WHERE " + idColumn() + " = ?", idOf(obj)));
		identityMap.remove(idOf(obj));
	}

	protected abstract T load(ResultSet row) throws SQLException;

	protected abstract void doInsert(T obj) throws SQLException;

	protected abstract void doUpdate(T obj) throws SQLException;

	protected abstract String tableName();

	protected abstract String idColumn();

	protected abstract int idOf(T obj);

	// Subtypes of User override this to join the user table (Class Table Inheritance)
	protected String selectSql() {
		return "SELECT * FROM " + tableName();
	}

	protected List<T> query(String sql, Object... params) {
		List<T> result = new ArrayList<>();
		try (PreparedStatement statement = prepare(sql, params); ResultSet row = statement.executeQuery()) {
			while (row.next()) {
				int id = row.getInt(idColumn());
				T obj = identityMap.get(id);
				if (obj == null) {
					obj = load(row);
					identityMap.put(id, obj);
				}
				result.add(obj);
			}
		} catch (SQLException e) {
			throw new IllegalStateException("Database error: " + e.getMessage(), e);
		}
		return result;
	}

	protected void execute(String sql, Object... params) throws SQLException {
		try (PreparedStatement statement = prepare(sql, params)) {
			statement.executeUpdate();
		}
	}

	private PreparedStatement prepare(String sql, Object... params) throws SQLException {
		PreparedStatement statement = db.getConnection().prepareStatement(sql);
		for (int i = 0; i < params.length; i++) {
			// dates, times and enums are stored as ISO-8601 / name TEXT (Data Model notes)
			Object value = params[i];
			statement.setObject(i + 1, value == null || value instanceof Integer || value instanceof String
					? value
					: value instanceof Boolean b ? (b ? 1 : 0) : value.toString());
		}
		return statement;
	}

	private interface SqlWork {
		void run() throws SQLException;
	}

	private void inTransaction(SqlWork work) {
		try {
			db.begin();
			try {
				work.run();
				db.commit();
			} catch (SQLException | RuntimeException e) {
				db.rollback();
				throw e;
			}
		} catch (SQLException e) {
			throw new IllegalStateException("Database error: " + e.getMessage(), e);
		}
	}
}
