package appointmenttracking.lists;

import java.util.List;

import appointmenttracking.MedicalService;
import appointmenttracking.persistence.ServiceMapper;

public class ServiceList {
    private List<MedicalService> services;
    private ServiceMapper serviceMapper;

    public ServiceList(ServiceMapper serviceMapper) {
        this.serviceMapper = serviceMapper;
        this.services = serviceMapper.findAll();
    }

    public void addService(MedicalService service) {
        serviceMapper.insert(service);
        services.add(service);
    }

    public void updateService(MedicalService service) {
        serviceMapper.update(service);
    }

    public List<MedicalService> getServices() {
        return services;
    }

    public MedicalService findService(int serviceId) {
        for (MedicalService service : services) {
            if (service.getServiceId() == serviceId) {
                return service;
            }
        }
        return null;
    }
}
