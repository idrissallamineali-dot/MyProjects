package controller;

import model.Parent;
import service.IParentService;
import java.util.List;

public class ParentController {
    private IParentService parentService;

    public ParentController() {
        this.parentService = RMIConnection.getService("parent-service", IParentService.class);
    }

    public boolean add(Parent parent) {
        try { return parentService.addParent(parent); }
        catch (Exception e) { e.printStackTrace(); return false; }
    }

    public Parent findById(int id) {
        try { return parentService.findParentById(id); }
        catch (Exception e) { e.printStackTrace(); return null; }
    }

    public Parent findByEmail(String email) {
        try { return parentService.findParentByEmail(email); }
        catch (Exception e) { e.printStackTrace(); return null; }
    }

    public List<Parent> findAll() {
        try { return parentService.findAllParents(); }
        catch (Exception e) { e.printStackTrace(); return null; }
    }

    public boolean update(Parent parent) {
        try { return parentService.updateParent(parent); }
        catch (Exception e) { e.printStackTrace(); return false; }
    }

    public boolean delete(int id) {
        try { return parentService.deleteParent(id); }
        catch (Exception e) { e.printStackTrace(); return false; }
    }
}
