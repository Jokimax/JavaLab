package org.jokimax.studentmanagement.util;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.jokimax.studentmanagement.model.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * PDF dokumentų generavimo valdiklis.
 */
public class PDFFileManager {
    /**
     * Eksportuoja grupių, studentų ir renginių lankomumą į PDF failą.
     */
    public static void exportAttendance(String path, ArrayList<Group> groups, ArrayList<Student> students, ArrayList<Event> events) throws Exception {
        PDDocument doc = new PDDocument();
        PDPage page = new PDPage(PDRectangle.A4);
        doc.addPage(page);

        float margin = 40;
        float y = page.getMediaBox().getHeight() - margin;
        float lineHeight = 14;

        PDType1Font font = PDType1Font.HELVETICA;
        int fontSize = 10;

        PDPageContentStream stream = new PDPageContentStream(doc, page);

        y -= 30;

        for (Group g : groups) {

            ArrayList<Event> groupEvents = new ArrayList<>();
            for (Event e : events)
                if (e.getGroup().equals(g))
                    groupEvents.add(e);

            if (groupEvents.isEmpty())
                continue;

            writeText(stream, g.getName(), margin, y, PDType1Font.HELVETICA_BOLD, 14);
            y -= 20;

            float pageWidth = page.getMediaBox().getWidth();
            float usableWidth = pageWidth - margin * 2;

            float studentColWidth = usableWidth * 0.30f;
            float eventColWidth = (usableWidth - studentColWidth) / groupEvents.size();

            List<String> headerTexts = new ArrayList<>();
            headerTexts.add("Student");
            for (Event e : groupEvents)
                headerTexts.add(e.getName() + " " + e.getDate());

            y = writeTableRow(stream, headerTexts, font, fontSize, margin, y, lineHeight,
                    studentColWidth, eventColWidth);

            for (Student s : students) {

                if (!g.getStudents().contains(s))
                    continue;

                List<String> row = new ArrayList<>();
                row.add(s.getName());

                for (Event e : groupEvents) {
                    boolean attended = e.getEventEntries().stream()
                            .anyMatch(ee -> ee.getStudent().equals(s) && ee.isAttended());
                    row.add(attended ? "attended" : "didn't attend");
                }

                y = writeTableRow(stream, row, font, fontSize, margin, y, lineHeight,
                        studentColWidth, eventColWidth);

                if (y < margin + 60) {
                    stream.close();
                    page = new PDPage(PDRectangle.A4);
                    doc.addPage(page);
                    stream = new PDPageContentStream(doc, page);
                    y = page.getMediaBox().getHeight() - margin;
                }
            }

            y -= 20;
        }

        stream.close();
        doc.save(path);
        doc.close();
    }

    private static float writeTableRow(
            PDPageContentStream cs,
            List<String> columns,
            PDType1Font font,
            int fontSize,
            float xStart,
            float y,
            float lineHeight,
            float studentColWidth,
            float eventColWidth
    ) throws IOException {

        float[] colWidths = new float[columns.size()];
        colWidths[0] = studentColWidth;
        for (int i = 1; i < columns.size(); i++)
            colWidths[i] = eventColWidth;

        List<List<String>> wrapped = new ArrayList<>();
        int maxLines = 1;

        for (int i = 0; i < columns.size(); i++) {
            List<String> w = wrapText(columns.get(i), font, fontSize, colWidths[i]);
            wrapped.add(w);
            maxLines = Math.max(maxLines, w.size());
        }

        for (int line = 0; line < maxLines; line++) {

            float x = xStart;
            for (int col = 0; col < columns.size(); col++) {
                String text = line < wrapped.get(col).size()
                        ? wrapped.get(col).get(line)
                        : "";
                writeText(cs, text, x, y, font, fontSize);
                x += colWidths[col];
            }

            y -= lineHeight;
        }

        return y;
    }

    private static void writeText(
            PDPageContentStream cs,
            String text,
            float x,
            float y,
            PDType1Font font,
            int size
    ) throws IOException {
        cs.beginText();
        cs.setFont(font, size);
        cs.newLineAtOffset(x, y);
        cs.showText(text);
        cs.endText();
    }

    private static java.util.List<String> wrapText(
            String text,
            PDType1Font font,
            int fontSize,
            float maxWidth
    ) throws IOException {

        List<String> lines = new ArrayList<>();
        String[] words = text.split(" ");
        StringBuilder line = new StringBuilder();

        for (String w : words) {
            String test = line + w + " ";
            float width = font.getStringWidth(test) / 1000 * fontSize;

            if (width > maxWidth) {
                lines.add(line.toString());
                line = new StringBuilder(w + " ");
            } else {
                line.append(w).append(" ");
            }
        }

        if (!line.isEmpty()) lines.add(line.toString());
        return lines;
    }

}
