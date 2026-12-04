package service;

public interface IMaintenanceService {
    
    public void requestMaintenance(int roomNumber, String type, String description);

    public void clearMaintenance(int roomNumber);

}
