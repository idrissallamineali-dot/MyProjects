package controller;

import model.Transcript;
import service.ITranscriptService;
import java.util.List;

public class TranscriptController {
    private ITranscriptService transcriptService;

    public TranscriptController() {
        this.transcriptService = RMIConnection.getService("transcript-service", ITranscriptService.class);
    }

    public boolean save(Transcript transcript) {
        try { return transcriptService.saveTranscript(transcript); }
        catch (Exception e) { e.printStackTrace(); return false; }
    }

    public List<Transcript> getByStudentId(int studentId) {
        try { return transcriptService.getTranscriptsByStudentId(studentId); }
        catch (Exception e) { e.printStackTrace(); return null; }
    }

    public List<Transcript> getByStudentName(String name) {
        try { return transcriptService.getTranscriptsByStudentName(name); }
        catch (Exception e) { e.printStackTrace(); return null; }
    }

    public List<Transcript> getAll() {
        try { return transcriptService.getAllTranscripts(); }
        catch (Exception e) { e.printStackTrace(); return null; }
    }

    public boolean update(Transcript transcript) {
        try { return transcriptService.updateTranscript(transcript); }
        catch (Exception e) { e.printStackTrace(); return false; }
    }

    public boolean delete(int id) {
        try { return transcriptService.deleteTranscript(id); }
        catch (Exception e) { e.printStackTrace(); return false; }
    }
}
