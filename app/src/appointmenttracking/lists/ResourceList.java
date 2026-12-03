package appointmenttracking.lists;

import java.util.ArrayList;
import java.util.List;

import appointmenttracking.Resource;

public class ResourceList {
    private List<Resource> resources = new ArrayList<>();

    public void addResource(Resource resource) {
        resources.add(resource);
    }

    public Resource findResource(int resourceId) {
        for (Resource r : resources) {
            if (r.getResourceId() == resourceId) {
                return r;
            }
        }
        return null;
    }

    public List<Resource> getResources() {
        return resources;
    }
}
