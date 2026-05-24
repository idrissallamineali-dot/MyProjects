package Util;

import model.Transcript;
import java.io.File;
import java.io.FileOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;


public class TranscriptPDFGenerator {

    
    private static final float PAGE_W  = 595f;  
    private static final float PAGE_H  = 842f;  
    private static final float MARGIN  = 50f;
    private static final float CONTENT_W = PAGE_W - 2 * MARGIN;

    
    private static final float[] NAVY   = {0.039f, 0.192f, 0.380f}; 
    private static final float[] GOLD   = {1.000f, 0.780f, 0.172f}; 
    private static final float[] LIGHT  = {0.953f, 0.961f, 0.976f}; 
    private static final float[] DARK   = {0.150f, 0.150f, 0.150f}; 
    private static final float[] GREY   = {0.600f, 0.600f, 0.600f}; 
    private static final float[] WHITE  = {1.000f, 1.000f, 1.000f};
    private static final float[] RED    = {0.800f, 0.100f, 0.100f};
    private static final float[] GREEN  = {0.100f, 0.500f, 0.100f};

    
    
    private static final float[] COL_X   = {MARGIN,   MARGIN+60, MARGIN+220, MARGIN+275};
    private static final float[] COL_W   = {60f,      160f,      55f,        220f};
    private static final String[] COL_HDR = {"Code",  "Course Name", "Grade", "Remarks"};
    private static final float ROW_H = 20f;

    

    
    public static void generate(String studentName, String studentEmail,
                                int studentId, List<Transcript> transcripts,
                                File outputFile) throws Exception {

        
        Map<String, Map<String, List<Transcript>>> grouped = groupByYearTerm(transcripts);

        PDFDoc doc = new PDFDoc();
        List<PageStream> pages = new ArrayList<>();
        PageStream ps = newPage(pages);
        float y = PAGE_H - MARGIN;

        
        y = drawSchoolHeader(ps, y);

        
        y = drawStudentInfo(ps, y, studentName, studentEmail, studentId);

        
        y -= 14;
        ps.fillColor(NAVY);
        ps.drawRect(MARGIN, y - 18, CONTENT_W, 18, true);
        ps.fillColor(WHITE);
        ps.text("ACADEMIC RECORD", MARGIN + 6, y - 13, "F2", 10);
        y -= 22;

        
        int totalCourses = 0;
        double gradeSum  = 0;
        int gradeCount   = 0;

        for (Map.Entry<String, Map<String, List<Transcript>>> yearEntry : grouped.entrySet()) {
            String year = yearEntry.getKey();
            for (Map.Entry<String, List<Transcript>> termEntry : yearEntry.getValue().entrySet()) {
                String term = termEntry.getKey();
                List<Transcript> rows = termEntry.getValue();

                
                float needed = 22 + ROW_H * 2 + 10;
                if (y - needed < MARGIN + 40) {
                    ps = newPage(pages);
                    y  = PAGE_H - MARGIN;
                    drawRunningHeader(ps, studentName);
                    y -= 25;
                }

                
                ps.strokeColor(NAVY);
                ps.lineWidth(0.5f);
                ps.drawLine(MARGIN, y - 1, PAGE_W - MARGIN, y - 1);
                ps.fillColor(LIGHT);
                ps.drawRect(MARGIN, y - 18, CONTENT_W, 18, true);
                ps.fillColor(NAVY);
                ps.text("Academic Year: " + year + "   |   Term: " + term,
                        MARGIN + 6, y - 13, "F2", 9);
                y -= 18;

                
                y = drawTableHeader(ps, y);

                
                for (int i = 0; i < rows.size(); i++) {
                    Transcript t = rows.get(i);

                    
                    if (y - ROW_H < MARGIN + 40) {
                        ps = newPage(pages);
                        y  = PAGE_H - MARGIN;
                        drawRunningHeader(ps, studentName);
                        y -= 25;
                        y  = drawTableHeader(ps, y);
                    }

                    
                    if (i % 2 == 0) {
                        ps.fillColor(LIGHT);
                        ps.drawRect(MARGIN, y - ROW_H, CONTENT_W, ROW_H, true);
                    }

                    
                    ps.strokeColor(new float[]{0.85f, 0.85f, 0.85f});
                    ps.lineWidth(0.4f);
                    ps.drawRect(MARGIN, y - ROW_H, CONTENT_W, ROW_H, false);

                    
                    for (int c = 1; c < COL_X.length; c++) {
                        ps.drawLine(COL_X[c], y, COL_X[c], y - ROW_H);
                    }

                    
                    ps.fillColor(DARK);
                    String code     = safe(t.getCourseCode());
                    String name     = truncate(safe(t.getCourseName()), 28);
                    String grade    = safe(t.getGrade());
                    String comments = truncate(safe(t.getTeacherComments()), 32);

                    ps.text(code,     COL_X[0] + 3, y - 14, "F1", 8.5f);
                    ps.text(name,     COL_X[1] + 3, y - 14, "F1", 8.5f);

                    
                    String gradeUp = grade.toUpperCase();
                    if (gradeUp.startsWith("F") || gradeUp.contains("FAIL")) ps.fillColor(RED);
                    else if (gradeUp.startsWith("A") || gradeUp.contains("EXCEL")) ps.fillColor(GREEN);
                    ps.text(grade,    COL_X[2] + 3, y - 14, "F2", 8.5f);
                    ps.fillColor(DARK);

                    ps.text(comments, COL_X[3] + 3, y - 14, "F1", 8f);

                    y -= ROW_H;
                    totalCourses++;

                    
                    try {
                        gradeSum += Double.parseDouble(grade.replaceAll("[^0-9.]", ""));
                        gradeCount++;
                    } catch (NumberFormatException ignored) {}
                }
                y -= 8; 
            }
        }

        
        if (y - 60 < MARGIN + 40) {
            ps = newPage(pages);
            y  = PAGE_H - MARGIN;
            drawRunningHeader(ps, studentName);
            y -= 30;
        }
        y -= 10;
        ps.fillColor(NAVY);
        ps.drawRect(MARGIN, y - 24, CONTENT_W, 24, true);
        ps.fillColor(GOLD);
        ps.text("SUMMARY", MARGIN + 6, y - 16, "F2", 10);
        ps.fillColor(WHITE);
        String avg = gradeCount > 0
            ? String.format(Locale.US, "%.1f", gradeSum / gradeCount)
            : "N/A";
        String summaryRight = "Total Courses: " + totalCourses
            + "     Numeric Average: " + avg;
        ps.text(summaryRight, MARGIN + 120, y - 16, "F1", 9);
        y -= 28;

        
        y -= 20;
        ps.strokeColor(GREY);
        ps.lineWidth(0.5f);
        ps.drawLine(MARGIN, y, MARGIN + 160, y);
        ps.drawLine(PAGE_W - MARGIN - 160, y, PAGE_W - MARGIN, y);
        y -= 14;
        ps.fillColor(GREY);
        ps.text("Registrar / Academic Dean", MARGIN, y, "F1", 8);
        ps.text("Parent / Guardian Signature", PAGE_W - MARGIN - 155, y, "F1", 8);

        y -= 30;
        String dateStr = java.time.LocalDate.now().toString();
        ps.fillColor(GREY);
        ps.text("Generated on " + dateStr + "  |  Aspiration Academy — Official Transcript",
                MARGIN, y, "F1", 7.5f);

        
        assemblePDF(doc, pages, outputFile);
    }

    

    private static float drawSchoolHeader(PageStream ps, float y) {
        
        ps.fillColor(NAVY);
        ps.drawRect(0, y - 70, PAGE_W, 70, true);

        
        ps.fillColor(GOLD);
        ps.drawRect(0, y - 5, PAGE_W, 5, true);

        
        ps.fillColor(WHITE);
        ps.text("ASPIRATION ACADEMY", MARGIN, y - 26, "F2", 18);

        
        ps.fillColor(GOLD);
        ps.text("Official Academic Transcript", MARGIN, y - 42, "F1", 10);

        
        ps.fillColor(WHITE);
        ps.text("P.O. Box 1234, Kigali, Rwanda  |  academicrecords@aspiration.ac.rw  |  +250 788 000 000",
                MARGIN, y - 56, "F1", 7.5f);

        y -= 75;
        return y;
    }

    private static void drawRunningHeader(PageStream ps, String studentName) {
        ps.fillColor(NAVY);
        ps.drawRect(0, PAGE_H - MARGIN - 14, PAGE_W, 14, true);
        ps.fillColor(WHITE);
        ps.text("ASPIRATION ACADEMY  —  ACADEMIC TRANSCRIPT  —  " + studentName.toUpperCase(),
                MARGIN, PAGE_H - MARGIN - 10, "F1", 7.5f);
    }

    private static float drawStudentInfo(PageStream ps, float y,
                                         String name, String email, int id) {
        y -= 14;
        
        ps.fillColor(LIGHT);
        ps.drawRect(MARGIN, y - 50, CONTENT_W, 50, true);
        ps.strokeColor(new float[]{0.85f, 0.85f, 0.85f});
        ps.lineWidth(0.5f);
        ps.drawRect(MARGIN, y - 50, CONTENT_W, 50, false);

        ps.fillColor(NAVY);
        ps.text("STUDENT INFORMATION", MARGIN + 8, y - 12, "F2", 9);

        ps.fillColor(DARK);
        ps.text("Full Name:   " + name,          MARGIN + 8, y - 26, "F1", 9);
        ps.text("Email:        " + email,         MARGIN + 8, y - 38, "F1", 9);
        ps.text("Student ID:  " + id,             MARGIN + 260, y - 26, "F1", 9);
        ps.text("Status:       Active",           MARGIN + 260, y - 38, "F1", 9);

        y -= 54;
        return y;
    }

    private static float drawTableHeader(PageStream ps, float y) {
        ps.fillColor(new float[]{0.20f, 0.35f, 0.55f});
        ps.drawRect(MARGIN, y - ROW_H, CONTENT_W, ROW_H, true);
        ps.fillColor(WHITE);
        for (int c = 0; c < COL_HDR.length; c++) {
            ps.text(COL_HDR[c], COL_X[c] + 3, y - 14, "F2", 8.5f);
        }
        y -= ROW_H;
        return y;
    }

    private static Map<String, Map<String, List<Transcript>>> groupByYearTerm(List<Transcript> list) {
        Map<String, Map<String, List<Transcript>>> result = new LinkedHashMap<>();
        for (Transcript t : list) {
            String year = t.getYear()  != null ? t.getYear()  : "Unknown Year";
            String term = t.getTerm()  != null ? t.getTerm()  : "Unknown Term";
            result.computeIfAbsent(year, k -> new LinkedHashMap<>())
                  .computeIfAbsent(term, k -> new ArrayList<>())
                  .add(t);
        }
        return result;
    }

    private static PageStream newPage(List<PageStream> pages) {
        PageStream ps = new PageStream();
        pages.add(ps);
        return ps;
    }

    private static String safe(String s) { return s != null ? s : ""; }

    private static String truncate(String s, int max) {
        if (s == null) return "";
        return s.length() > max ? s.substring(0, max - 1) + "…" : s;
    }

    

    private static void assemblePDF(PDFDoc doc, List<PageStream> pages, File out) throws Exception {
        doc.addObject("<< /Type /Catalog /Pages 2 0 R >>");

        int count = pages.size();
        StringBuilder kids = new StringBuilder("[ ");
        for (int i = 0; i < count; i++) kids.append((5 + 2 * i)).append(" 0 R ");
        kids.append("]");
        doc.addObject("<< /Type /Pages /Kids " + kids + " /Count " + count + " >>");
        doc.addObject("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>");
        doc.addObject("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold >>");

        for (int i = 0; i < count; i++) {
            int streamId = 5 + 2 * i + 1;
            doc.addObject("<< /Type /Page /Parent 2 0 R "
                + "/Resources << /Font << /F1 3 0 R /F2 4 0 R >> >> "
                + "/MediaBox [0 0 595 842] /Contents " + streamId + " 0 R >>");
            doc.addObject(pages.get(i).toBytes());
        }

        try (FileOutputStream fos = new FileOutputStream(out)) {
            doc.writeTo(fos);
        }
    }

    

    
    private static class PageStream {
        private final StringBuilder sb = new StringBuilder();

        void fillColor(float[] rgb) {
            sb.append(fmt(rgb[0])).append(' ').append(fmt(rgb[1])).append(' ').append(fmt(rgb[2])).append(" rg\n");
        }
        void strokeColor(float[] rgb) {
            sb.append(fmt(rgb[0])).append(' ').append(fmt(rgb[1])).append(' ').append(fmt(rgb[2])).append(" RG\n");
        }
        void lineWidth(float w) { sb.append(String.format(Locale.US, "%.2f w\n", w)); }
        void drawLine(float x1, float y1, float x2, float y2) {
            sb.append(String.format(Locale.US, "%.2f %.2f m %.2f %.2f l S\n", x1, y1, x2, y2));
        }
        void drawRect(float x, float y, float w, float h, boolean fill) {
            sb.append(String.format(Locale.US, "%.2f %.2f %.2f %.2f re %s\n", x, y, w, h, fill ? "f" : "S"));
        }
        void text(String text, float x, float y, String font, float size) {
            sb.append("BT\n")
              .append("/").append(font).append(' ').append(String.format(Locale.US, "%.1f", size)).append(" Tf\n")
              .append(String.format(Locale.US, "%.2f %.2f Td\n", x, y))
              .append("(").append(escape(text)).append(") Tj\n")
              .append("ET\n");
        }
        byte[] toBytes() throws Exception {
            byte[] content = sb.toString().getBytes("ISO-8859-1");
            String header  = "<< /Length " + content.length + " >>\nstream\n";
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            bos.write(header.getBytes("ISO-8859-1"));
            bos.write(content);
            bos.write("\nendstream".getBytes("ISO-8859-1"));
            return bos.toByteArray();
        }
        private static String fmt(float v) { return String.format(Locale.US, "%.3f", v); }
        private static String escape(String s) {
            if (s == null) return "";
            StringBuilder b = new StringBuilder();
            for (char c : s.toCharArray()) {
                if (c == '(' || c == ')') b.append('\\').append(c);
                else if (c == '\\')       b.append("\\\\");
                else if (c > 127)         b.append('?');  
                else                      b.append(c);
            }
            return b.toString();
        }
    }

    
    private static class PDFDoc {
        private final List<byte[]> objects = new ArrayList<>();
        private final List<Integer> offsets = new ArrayList<>();

        void addObject(String s) throws Exception { addObject(s.getBytes("ISO-8859-1")); }
        void addObject(byte[] data) { objects.add(data); }

        void writeTo(OutputStream os) throws Exception {
            byte[] hdr = "%PDF-1.4\n%\u00e2\u00e3\u00cf\u00d3\n".getBytes("ISO-8859-1");
            os.write(hdr);
            int cur = hdr.length;
            for (int i = 0; i < objects.size(); i++) {
                offsets.add(cur);
                byte[] nh = ((i + 1) + " 0 obj\n").getBytes("ISO-8859-1");
                os.write(nh); cur += nh.length;
                os.write(objects.get(i)); cur += objects.get(i).length;
                byte[] nf = "\nendobj\n".getBytes("ISO-8859-1");
                os.write(nf); cur += nf.length;
            }
            int xrefStart = cur;
            String xh = "xref\n0 " + (objects.size() + 1) + "\n0000000000 65535 f \n";
            os.write(xh.getBytes("ISO-8859-1"));
            for (int o : offsets) {
                os.write(String.format(Locale.US, "%010d 00000 n \n", o).getBytes("ISO-8859-1"));
            }
            String trailer = "trailer\n<< /Size " + (objects.size() + 1) + " /Root 1 0 R >>\nstartxref\n" + xrefStart + "\n%%EOF\n";
            os.write(trailer.getBytes("ISO-8859-1"));
        }
    }
}
