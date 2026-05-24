package Util;

import javax.swing.JTable;
import java.io.File;
import java.io.OutputStream;
import java.io.ByteArrayOutputStream;
import java.io.FileOutputStream;
import java.io.PrintWriter;
import java.io.OutputStreamWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MiniPDFGenerator {

    private static class PDFDocument {
        private final List<byte[]> objects = new ArrayList<>();
        private final List<Integer> offsets = new ArrayList<>();

        public int addObject(String content) throws Exception {
            return addObject(content.getBytes("ISO-8859-1"));
        }

        public int addObject(byte[] data) {
            objects.add(data);
            return objects.size(); 
        }

        public void writeTo(OutputStream os) throws Exception {
            byte[] header = "%PDF-1.4\n%\u00e2\u00e3\u00cf\u00d3\n".getBytes("ISO-8859-1");
            os.write(header);
            int currentOffset = header.length;

            for (int i = 0; i < objects.size(); i++) {
                offsets.add(currentOffset);
                String objHeader = (i + 1) + " 0 obj\n";
                byte[] objHeaderBytes = objHeader.getBytes("ISO-8859-1");
                os.write(objHeaderBytes);
                currentOffset += objHeaderBytes.length;

                byte[] data = objects.get(i);
                os.write(data);
                currentOffset += data.length;

                byte[] objFooter = "\nendobj\n".getBytes("ISO-8859-1");
                os.write(objFooter);
                currentOffset += objFooter.length;
            }

            int startXref = currentOffset;
            String xrefHeader = "xref\n0 " + (objects.size() + 1) + "\n0000000000 65535 f \n";
            byte[] xrefHeaderBytes = xrefHeader.getBytes("ISO-8859-1");
            os.write(xrefHeaderBytes);
            currentOffset += xrefHeaderBytes.length;

            for (int i = 0; i < offsets.size(); i++) {
                String xrefEntry = String.format(Locale.US, "%010d 00000 n \n", offsets.get(i));
                byte[] xrefEntryBytes = xrefEntry.getBytes("ISO-8859-1");
                os.write(xrefEntryBytes);
            }

            String trailer = "trailer\n<< /Size " + (objects.size() + 1) + " /Root 1 0 R >>\nstartxref\n" + startXref + "\n%%EOF\n";
            os.write(trailer.getBytes("ISO-8859-1"));
        }
    }

    private static class PageContentStream {
        private final StringBuilder sb = new StringBuilder();

        public void setStrokeColor(float r, float g, float b) {
            sb.append(String.format(Locale.US, "%.2f %.2f %.2f RG\n", r, g, b));
        }

        public void setFillColor(float r, float g, float b) {
            sb.append(String.format(Locale.US, "%.2f %.2f %.2f rg\n", r, g, b));
        }

        public void setLineWidth(float w) {
            sb.append(String.format(Locale.US, "%.2f w\n", w));
        }

        public void drawLine(float x1, float y1, float x2, float y2) {
            sb.append(String.format(Locale.US, "%.2f %.2f m %.2f %.2f l S\n", x1, y1, x2, y2));
        }

        public void drawRect(float x, float y, float w, float h, boolean fill) {
            sb.append(String.format(Locale.US, "%.2f %.2f %.2f %.2f re %s\n", x, y, w, h, fill ? "f" : "S"));
        }

        public void drawText(String text, float x, float y, String fontTag, float fontSize) {
            sb.append("BT\n")
              .append("/").append(fontTag).append(" ").append(fontSize).append(" Tf\n")
              .append(String.format(Locale.US, "%.2f %.2f Td\n", x, y))
              .append("(").append(escapePDFText(text)).append(") Tj\n")
              .append("ET\n");
        }

        public byte[] toBytes() throws Exception {
            byte[] contentBytes = sb.toString().getBytes("ISO-8859-1");
            String header = "<< /Length " + contentBytes.length + " >>\nstream\n";
            String footer = "\nendstream";

            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            bos.write(header.getBytes("ISO-8859-1"));
            bos.write(contentBytes);
            bos.write(footer.getBytes("ISO-8859-1"));
            return bos.toByteArray();
        }
    }

    private static String escapePDFText(String text) {
        if (text == null) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '(' || c == ')') {
                sb.append('\\').append(c);
            } else if (c == '\\') {
                sb.append("\\\\");
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    public static void generatePDF(JTable table, File file, String title) throws Exception {
        int colCount = table.getColumnCount();
        int rowCount = table.getRowCount();
        String[] headers = new String[colCount];
        for (int col = 0; col < colCount; col++) {
            headers[col] = table.getColumnName(col);
        }
        String[][] data = new String[rowCount][colCount];
        for (int row = 0; row < rowCount; row++) {
            for (int col = 0; col < colCount; col++) {
                Object val = table.getValueAt(row, col);
                data[row][col] = (val != null) ? val.toString() : "";
            }
        }
        generatePDF(headers, data, file, title);
    }

    public static void generatePDF(String[] headers, String[][] data, File file, String title) throws Exception {
        PDFDocument doc = new PDFDocument();

        int rowCount = data.length;
        int colCount = headers.length;

        
        float usableWidth = 595 - 80; 
        float[] colWidths = new float[colCount];
        float fixedTotal = 0;
        int dynamicCount = 0;
        for (int i = 0; i < colCount; i++) {
            String colName = headers[i].toLowerCase();
            if (colName.contains("id")) {
                colWidths[i] = 40;
                fixedTotal += 40;
            } else if (colName.contains("email")) {
                colWidths[i] = 125;
                fixedTotal += 125;
            } else if (colName.contains("phone")) {
                colWidths[i] = 90;
                fixedTotal += 90;
            } else if (colName.contains("grade") || colName.contains("term") || colName.contains("year") || colName.contains("status")) {
                colWidths[i] = 60;
                fixedTotal += 60;
            } else {
                colWidths[i] = -1; 
                dynamicCount++;
            }
        }

        float dynamicWidth = (usableWidth - fixedTotal) / (dynamicCount > 0 ? dynamicCount : 1);
        if (dynamicWidth < 50) dynamicWidth = 50;
        for (int i = 0; i < colCount; i++) {
            if (colWidths[i] == -1) {
                colWidths[i] = dynamicWidth;
            }
        }

        List<PageContentStream> pages = new ArrayList<>();

        int currentRow = 0;
        int pageNum = 1;

        while (currentRow < rowCount || pageNum == 1) {
            PageContentStream pcs = new PageContentStream();
            pages.add(pcs);

            float y = 790;

            
            pcs.setFillColor(0.2f, 0.2f, 0.2f);
            pcs.drawText("ASPIRATION ACADEMY", 40, y, "F2", 10);
            String dateStr = java.time.LocalDate.now().toString();
            pcs.drawText("Generated: " + dateStr, 595 - 40 - 100, y, "F1", 9);

            if (pageNum == 1) {
                
                y -= 25;
                pcs.setFillColor(0.1f, 0.3f, 0.6f); 
                pcs.drawText(title.toUpperCase(), 40, y, "F2", 16);

                
                y -= 15;
                pcs.setStrokeColor(0.1f, 0.3f, 0.6f);
                pcs.setLineWidth(1.5f);
                pcs.drawLine(40, y, 595 - 40, y);

                y -= 5;
                pcs.setStrokeColor(0.7f, 0.7f, 0.7f);
                pcs.setLineWidth(0.5f);
                pcs.drawLine(40, y, 595 - 40, y);

                y -= 25;
            } else {
                
                y -= 15;
                pcs.setStrokeColor(0.7f, 0.7f, 0.7f);
                pcs.setLineWidth(0.5f);
                pcs.drawLine(40, y, 595 - 40, y);

                y -= 20;
            }

            
            pcs.setFillColor(0.1f, 0.3f, 0.6f); 
            pcs.drawRect(40, y - 22, usableWidth, 22, true);

            float currentX = 40;
            pcs.setFillColor(1.0f, 1.0f, 1.0f); 
            for (int i = 0; i < colCount; i++) {
                float textWidth = headers[i].length() * 5.0f; 
                float textX = currentX + (colWidths[i] - textWidth) / 2.0f;
                if (textX < currentX + 3) textX = currentX + 3;
                pcs.drawText(headers[i], textX, y - 15, "F2", 9);
                currentX += colWidths[i];
            }

            y -= 22;

            
            int rowsOnThisPage = (pageNum == 1) ? 31 : 34;
            int rowsDrawn = 0;

            while (currentRow < rowCount && rowsDrawn < rowsOnThisPage) {
                
                if (currentRow % 2 == 1) {
                    pcs.setFillColor(0.96f, 0.97f, 0.99f);
                    pcs.drawRect(40, y - 20, usableWidth, 20, true);
                }

                
                pcs.setStrokeColor(0.85f, 0.85f, 0.85f);
                pcs.setLineWidth(0.5f);
                pcs.drawRect(40, y - 20, usableWidth, 20, false);

                
                float vertX = 40;
                for (int i = 0; i < colCount - 1; i++) {
                    vertX += colWidths[i];
                    pcs.drawLine(vertX, y, vertX, y - 20);
                }

                
                pcs.setFillColor(0.15f, 0.15f, 0.15f);
                float cellX = 40;
                for (int col = 0; col < colCount; col++) {
                    String val = data[currentRow][col];
                    int maxChars = (int) (colWidths[col] / (9.0f * 0.55f));
                    if (val.length() > maxChars) {
                        val = val.substring(0, Math.max(0, maxChars - 3)) + "...";
                    }
                    pcs.drawText(val, cellX + 5, y - 14, "F1", 8.5f);
                    cellX += colWidths[col];
                }

                y -= 20;
                currentRow++;
                rowsDrawn++;
            }

            
            pcs.setFillColor(0.4f, 0.4f, 0.4f);
            pcs.drawText("Page " + pageNum, 595 / 2 - 15, 30, "F1", 9);

            pageNum++;
            if (currentRow >= rowCount) {
                break;
            }
        }

        
        doc.addObject("<< /Type /Catalog /Pages 2 0 R >>");

        int pageCount = pages.size();
        StringBuilder kids = new StringBuilder("[ ");
        for (int i = 0; i < pageCount; i++) {
            kids.append((5 + 2 * i)).append(" 0 R ");
        }
        kids.append("]");
        doc.addObject("<< /Type /Pages /Kids " + kids.toString() + " /Count " + pageCount + " >>");

        doc.addObject("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>");
        doc.addObject("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold >>");

        for (int i = 0; i < pageCount; i++) {
            int pageStreamId = 5 + 2 * i + 1;
            doc.addObject("<< /Type /Page /Parent 2 0 R /Resources << /Font << /F1 3 0 R /F2 4 0 R >> >> /MediaBox [0 0 595 842] /Contents " + pageStreamId + " 0 R >>");
            doc.addObject(pages.get(i).toBytes());
        }

        FileOutputStream fos = new FileOutputStream(file);
        try {
            doc.writeTo(fos);
        } finally {
            fos.close();
        }
    }
}
