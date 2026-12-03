package appointmenttracking;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MedicalService {
    private int serviceId;
    private String name;
    private int duration;
    private boolean referral;
    private List<Resource> resources = new ArrayList<>();

    public MedicalService(int serviceId, String name, int duration, boolean referral) {
        this.serviceId = serviceId;
        this.name = name;
        this.duration = duration;
        this.referral = referral;
    }

    public boolean requiresReferral() {
        return referral;
    }

    public int getServiceId() {
        return serviceId;
    }

    public String getName() {
        return name;
    }

    public int getDuration() {
        return duration;
    }

    public List<Resource> getRequiredResources() {
        return Collections.unmodifiableList(resources);
    }

    public boolean requires(Resource resource) {
        return resources.contains(resource);
    }

    public void addRequiredResource(Resource resource) {
        if (resource == null) {
            throw new IllegalArgumentException("resource is required");
        }
        if (!resources.contains(resource)) {
            resources.add(resource);
        }
    }
}