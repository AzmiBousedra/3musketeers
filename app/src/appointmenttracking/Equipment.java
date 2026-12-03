package appointmenttracking;

import appointmenttracking.types.EquipmentType;

public class Equipment extends Resource {
    private EquipmentType equipmentType;

    public Equipment(String name, EquipmentType equipmentType) {
        super(name);
        this.equipmentType = equipmentType;
    }

    public EquipmentType getEquipmentType() {
        return equipmentType;
    }

}
