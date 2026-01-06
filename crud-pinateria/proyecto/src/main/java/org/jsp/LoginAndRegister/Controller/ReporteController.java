package org.jsp.LoginAndRegister.Controller;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.jsp.LoginAndRegister.Entity.Venta;
import org.jsp.LoginAndRegister.Repository.VentaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.awt.Color;
import java.math.BigDecimal;

@Controller
public class ReporteController {

    @Autowired
    private VentaRepository ventaRepository;

    @GetMapping("/reportes/ventas/pdf")
    public void exportToPDF(HttpServletResponse response) throws DocumentException, IOException {
        response.setContentType("application/pdf");
        DateFormat dateFormatter = new SimpleDateFormat("yyyy-MM-dd_HH:mm:ss");
        String currentDateTime = dateFormatter.format(new Date());

        String headerKey = "Content-Disposition";
        String headerValue = "attachment; filename=Reporte_Ventas_" + currentDateTime + ".pdf";
        response.setHeader(headerKey, headerValue);

        List<Venta> listVentas = ventaRepository.findAll();

        Document document = new Document(PageSize.A4.rotate());
        PdfWriter.getInstance(document, response.getOutputStream());

        document.open();

        // 1. LOGO
        try {
            ClassPathResource imgFile = new ClassPathResource("static/images/logo_happy_children.jpg");
            Image logo = Image.getInstance(imgFile.getURL());
            logo.scaleToFit(120, 120);
            logo.setAlignment(Element.ALIGN_CENTER);
            logo.setSpacingAfter(10);
            document.add(logo);
        } catch (Exception e) {
            System.err.println("Error cargando logo: " + e.getMessage());
        }

        // 2. TÍTULO Y ENCABEZADO
        Font fontTitle = FontFactory.getFont(FontFactory.HELVETICA_BOLD);
        fontTitle.setSize(26);
        fontTitle.setColor(new Color(216, 27, 96)); // Pink #d81b60

        Paragraph title = new Paragraph("Reporte Oficial de Ventas", fontTitle);
        title.setAlignment(Paragraph.ALIGN_CENTER);
        document.add(title);

        Font fontSubtitle = FontFactory.getFont(FontFactory.HELVETICA);
        fontSubtitle.setSize(14);
        fontSubtitle.setColor(new Color(255, 152, 0)); // Orange #ff9800
        Paragraph subtitle = new Paragraph("Happy Children - Piñatería", fontSubtitle);
        subtitle.setAlignment(Paragraph.ALIGN_CENTER);
        subtitle.setSpacingAfter(20);
        document.add(subtitle);

        // FECHA
        Font fontDate = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE);
        fontDate.setSize(10);
        fontDate.setColor(Color.DARK_GRAY);
        Paragraph datePar = new Paragraph("Fecha de Emisión: " + new Date(), fontDate);
        datePar.setAlignment(Paragraph.ALIGN_RIGHT);
        datePar.setSpacingAfter(15);
        document.add(datePar);

        // 3. TABLA
        PdfPTable table = new PdfPTable(7);
        table.setWidthPercentage(100f);
        // Ajuste de anchos para mejor visual
        table.setWidths(new float[] { 1.0f, 2.0f, 3.5f, 2.5f, 2.0f, 2.5f, 2.0f });
        table.setSpacingBefore(10);

        writeTableHeader(table);

        BigDecimal granTotal = BigDecimal.ZERO;
        int i = 0;
        for (Venta venta : listVentas) {
            i++;
            writeTableRow(table, venta, i % 2 != 0); // Alternar colores
            if (venta.getTotal() != null) {
                granTotal = granTotal.add(venta.getTotal());
            }
        }

        document.add(table);

        // 4. TOTAL Y PIE DE PÁGINA
        PdfPTable footerTable = new PdfPTable(1);
        footerTable.setWidthPercentage(100f);
        footerTable.setSpacingBefore(20);

        PdfPCell totalCell = new PdfPCell();
        totalCell.setBorder(Rectangle.NO_BORDER);
        totalCell.setHorizontalAlignment(Element.ALIGN_RIGHT);

        Font fontTotalLabel = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, Color.BLACK);
        Font fontTotalValue = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, new Color(216, 27, 96)); // Pink

        Paragraph pTotal = new Paragraph();
        pTotal.add(new Chunk("Total Acumulado: ", fontTotalLabel));
        pTotal.add(new Chunk("$" + granTotal.toString(), fontTotalValue));
        totalCell.addElement(pTotal);

        footerTable.addCell(totalCell);
        document.add(footerTable);

        document.close();
    }

    private void writeTableHeader(PdfPTable table) {
        PdfPCell cell = new PdfPCell();
        cell.setBackgroundColor(new Color(33, 150, 243)); // Blue Header
        cell.setPadding(10);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setBorderWidth(1.5f);
        cell.setBorderColor(Color.WHITE);

        Font font = FontFactory.getFont(FontFactory.HELVETICA_BOLD);
        font.setColor(Color.WHITE);
        font.setSize(12);

        String[] headers = { "ID", "Factura", "Cliente", "Empleado", "Método", "Fecha", "Total" };

        for (String header : headers) {
            cell.setPhrase(new Phrase(header, font));
            table.addCell(cell);
        }
    }

    private void writeTableRow(PdfPTable table, Venta venta, boolean alternate) {
        Font fontData = FontFactory.getFont(FontFactory.HELVETICA);
        fontData.setSize(11);
        fontData.setColor(Color.DARK_GRAY);

        Color bgColor = alternate ? new Color(227, 242, 253) : Color.WHITE; // Light Blue alternating

        addCell(table, String.valueOf(venta.getId_venta()), fontData, bgColor);
        addCell(table, venta.getNumero_factura() != null ? venta.getNumero_factura() : "-", fontData, bgColor);
        addCell(table,
                venta.getCliente() != null ? venta.getCliente().getNombres() + " " + venta.getCliente().getApellidos()
                        : "N/A",
                fontData, bgColor);
        addCell(table, venta.getEmpleado() != null ? venta.getEmpleado().getNombres() : "N/A", fontData, bgColor);
        addCell(table, venta.getMetodo_pago() != null ? venta.getMetodo_pago() : "N/A", fontData, bgColor);
        addCell(table, venta.getFecha_venta() != null ? venta.getFecha_venta().toString() : "-", fontData, bgColor);

        // Total column bold
        Font fontPrice = FontFactory.getFont(FontFactory.HELVETICA_BOLD);
        fontPrice.setSize(11);
        fontPrice.setColor(new Color(230, 81, 0)); // Dark Orange
        addCell(table, venta.getTotal() != null ? "$" + venta.getTotal() : "$0.00", fontPrice, bgColor);
    }

    private void addCell(PdfPTable table, String text, Font font, Color bgColor) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(bgColor);
        cell.setPadding(8);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setBorderColor(new Color(220, 220, 220));
        table.addCell(cell);
    }
}
