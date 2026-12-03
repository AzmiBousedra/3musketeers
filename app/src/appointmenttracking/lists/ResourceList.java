package appointmenttracking.lists;

import java.util.List;

import appointmenttracking.Resource;
import appointmenttracking.persistence.ResourceMapper;

public class ResourceList {
    private List<Resource> resources;
    private ResourceMapper resourceMapper;

    public ResourceList(ResourceMapper resourceMapper) {
        this.resourceMapper = resourceMapper;
        this.resources = resourceMapper.findAll();
    }

    public void addResource(Resource resource) {
        resourceMapper.insert(resource);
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
