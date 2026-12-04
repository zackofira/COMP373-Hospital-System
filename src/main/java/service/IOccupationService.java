package service;

public interface IOccupationService {
    
    public void requestPatient(int roomNumber, String name, String description);

    public void clearPatient(int roomNumber);

}
