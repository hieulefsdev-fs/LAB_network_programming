package vn.edu.dau.exam.client.util;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

/**
 * Đọc / ghi file Excel .xlsx đơn giản (sheet đầu tiên, chỉ giá trị chữ và số) bằng thư viện chuẩn của Java.
 * File .xlsx là file zip chứa các file XML.
 */
public final class XlsxDoc {
    private XlsxDoc() {}

    /** Trả về các dòng của sheet đầu tiên; phần tử i là dòng Excel số i + 1. */
    public static List<List<String>> doc(Path file) throws IOException {
        try (ZipFile zip = new ZipFile(file.toFile())) {
            List<String> chung = new ArrayList<>();
            ZipEntry ss = zip.getEntry("xl/sharedStrings.xml");
            if (ss != null) {
                NodeList si = xml(zip.getInputStream(ss).readAllBytes()).getElementsByTagNameNS("*", "si");
                for (int i = 0; i < si.getLength(); i++) chung.add(chu((Element) si.item(i)));
            }
            ZipEntry sheet = zip.getEntry("xl/worksheets/sheet1.xml");
            if (sheet == null) throw new IOException("File không có sheet1 - hãy dùng file Excel .xlsx theo mẫu");
            Map<Integer, List<String>> dong = new HashMap<>();
            int max = 0;
            NodeList rows = xml(zip.getInputStream(sheet).readAllBytes()).getElementsByTagNameNS("*", "row");
            for (int i = 0; i < rows.getLength(); i++) {
                Element row = (Element) rows.item(i);
                int so = Integer.parseInt(row.getAttribute("r"));
                List<String> o = new ArrayList<>();
                NodeList cs = row.getElementsByTagNameNS("*", "c");
                for (int j = 0; j < cs.getLength(); j++) {
                    Element c = (Element) cs.item(j);
                    int cot = cot(c.getAttribute("r"), o.size());
                    while (o.size() < cot) o.add("");
                    o.add(giaTri(c, chung));
                }
                dong.put(so, o);
                max = Math.max(max, so);
            }
            List<List<String>> kq = new ArrayList<>();
            for (int r = 1; r <= max; r++) kq.add(dong.getOrDefault(r, List.of()));
            return kq;
        } catch (IOException e) {
            throw e;
        } catch (Exception e) {
            throw new IOException("Không đọc được file Excel: " + e.getMessage(), e);
        }
    }

    private static String giaTri(Element c, List<String> chung) {
        String t = c.getAttribute("t");
        if ("inlineStr".equals(t)) return chu(c).trim();
        NodeList v = c.getElementsByTagNameNS("*", "v");
        String s = v.getLength() == 0 ? "" : v.item(0).getTextContent();
        if ("s".equals(t)) return chung.get(Integer.parseInt(s.trim())).trim();
        if (s.endsWith(".0")) s = s.substring(0, s.length() - 2);    // số nguyên Excel lưu dạng 3.0
        return s.trim();
    }

    /** Ghép mọi thẻ <t> bên trong (chữ có định dạng được chia nhiều đoạn). */
    private static String chu(Element e) {
        StringBuilder sb = new StringBuilder();
        NodeList ts = e.getElementsByTagNameNS("*", "t");
        for (int i = 0; i < ts.getLength(); i++) sb.append(ts.item(i).getTextContent());
        return sb.toString();
    }

    /** "C5" -> 2 (cột tính từ 0). */
    private static int cot(String ref, int macDinh) {
        if (ref == null || ref.isEmpty()) return macDinh;
        int n = 0;
        for (char ch : ref.toCharArray()) {
            if (!Character.isLetter(ch)) break;
            n = n * 26 + (Character.toUpperCase(ch) - 'A' + 1);
        }
        return n - 1;
    }

    private static Document xml(byte[] b) throws Exception {
        DocumentBuilderFactory f = DocumentBuilderFactory.newInstance();
        f.setNamespaceAware(true);
        f.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        f.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        DocumentBuilder db = f.newDocumentBuilder();
        return db.parse(new ByteArrayInputStream(b));
    }

    /** Ghi các dòng ra file .xlsx (mọi ô dạng chữ), dòng đầu in đậm làm tiêu đề. */
    public static void ghi(Path file, List<List<String>> ds) throws IOException {
        StringBuilder sh = new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                + "<worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\"><sheetData>");
        for (int r = 0; r < ds.size(); r++) {
            sh.append("<row r=\"").append(r + 1).append("\">");
            List<String> o = ds.get(r);
            for (int c = 0; c < o.size(); c++) {
                sh.append("<c r=\"").append((char) ('A' + c)).append(r + 1).append("\" t=\"inlineStr\"")
                        .append(r == 0 ? " s=\"1\"" : "").append("><is><t xml:space=\"preserve\">")
                        .append(esc(o.get(c))).append("</t></is></c>");
            }
            sh.append("</row>");
        }
        sh.append("</sheetData></worksheet>");
        try (OutputStream os = Files.newOutputStream(file); ZipOutputStream z = new ZipOutputStream(os)) {
            them(z, "[Content_Types].xml", "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                    + "<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">"
                    + "<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>"
                    + "<Default Extension=\"xml\" ContentType=\"application/xml\"/>"
                    + "<Override PartName=\"/xl/workbook.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml\"/>"
                    + "<Override PartName=\"/xl/worksheets/sheet1.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/>"
                    + "<Override PartName=\"/xl/styles.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml\"/>"
                    + "</Types>");
            them(z, "_rels/.rels", "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                    + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
                    + "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"xl/workbook.xml\"/>"
                    + "</Relationships>");
            them(z, "xl/workbook.xml", "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                    + "<workbook xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\" "
                    + "xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\">"
                    + "<sheets><sheet name=\"Sheet1\" sheetId=\"1\" r:id=\"rId1\"/></sheets></workbook>");
            them(z, "xl/_rels/workbook.xml.rels", "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                    + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
                    + "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"worksheets/sheet1.xml\"/>"
                    + "<Relationship Id=\"rId2\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles\" Target=\"styles.xml\"/>"
                    + "</Relationships>");
            them(z, "xl/styles.xml", "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                    + "<styleSheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">"
                    + "<fonts count=\"2\"><font><sz val=\"11\"/><name val=\"Calibri\"/></font>"
                    + "<font><b/><sz val=\"11\"/><name val=\"Calibri\"/></font></fonts>"
                    + "<fills count=\"2\"><fill><patternFill patternType=\"none\"/></fill><fill><patternFill patternType=\"gray125\"/></fill></fills>"
                    + "<borders count=\"1\"><border><left/><right/><top/><bottom/><diagonal/></border></borders>"
                    + "<cellStyleXfs count=\"1\"><xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\"/></cellStyleXfs>"
                    + "<cellXfs count=\"2\"><xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\"/>"
                    + "<xf numFmtId=\"0\" fontId=\"1\" fillId=\"0\" borderId=\"0\" xfId=\"0\" applyFont=\"1\"/></cellXfs>"
                    + "</styleSheet>");
            them(z, "xl/worksheets/sheet1.xml", sh.toString());
        }
    }

    private static void them(ZipOutputStream z, String ten, String noiDung) throws IOException {
        z.putNextEntry(new ZipEntry(ten));
        z.write(noiDung.getBytes(StandardCharsets.UTF_8));
        z.closeEntry();
    }

    private static String esc(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}