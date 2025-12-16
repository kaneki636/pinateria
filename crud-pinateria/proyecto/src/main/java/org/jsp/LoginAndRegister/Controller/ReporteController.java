package org.jsp.LoginAndRegister.Controller;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.jsp.LoginAndRegister.Entity.Venta;
import org.jsp.LoginAndRegister.Repository.VentaRepository;
import org.springframework.beans.factory.annotation.Autowired;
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

        Document document = new Document(PageSize.A4.rotate()); // Horizontal para más espacio
        PdfWriter.getInstance(document, response.getOutputStream());

        document.open();

        // TÍTULO
        Font fontTitle = FontFactory.getFont(FontFactory.HELVETICA_BOLD);
        fontTitle.setSize(22);
        fontTitle.setColor(new Color(0, 51, 102)); // Dark Blue

        Paragraph title = new Paragraph("Reporte de Ventas - Happy Children", fontTitle);
        title.setAlignment(Paragraph.ALIGN_CENTER);
        document.add(title);

        // FECHA
        Font fontDate = FontFactory.getFont(FontFactory.HELVETICA);
        fontDate.setSize(10);
        fontDate.setColor(Color.GRAY);
        Paragraph datePar = new Paragraph("Generado el: " + new Date(), fontDate);
        datePar.setAlignment(Paragraph.ALIGN_RIGHT);
        datePar.setSpacingAfter(20);
        document.add(datePar);

        // TABLA
        PdfPTable table = new PdfPTable(7); // Columnas aumentadas
        table.setWidthPercentage(100f);
        table.setWidths(new float[] { 1.0f, 2.0f, 3.0f, 2.5f, 2.0f, 2.0f, 2.0f });
        table.setSpacingBefore(10);

        writeTableHeader(table);

        BigDecimal granTotal = BigDecimal.ZERO;

        for (Venta venta : listVentas) {
            writeTableRow(table, venta, venta.getId_venta() % 2 == 0); // Alternar color si se quisiera logicamente,
                                                                       // aqui básico
            if (venta.getTotal() != null) {
                granTotal = granTotal.add(venta.getTotal());
            }
        }

        document.add(table);

        // TOTAL GENERAL
        Font fontTotal = FontFactory.getFont(FontFactory.HELVETICA_BOLD);
        fontTotal.setSize(14);
        Paragraph totalPar = new Paragraph("Gran Total de Ventas: $" + granTotal.toString(), fontTotal);
        totalPar.setAlignment(Paragraph.ALIGN_RIGHT);
        totalPar.setSpacingBefore(15);
        document.add(totalPar);

        document.close();
    }

    private void writeTableHeader(PdfPTable table) {
        PdfPCell cell = new PdfPCell();
        cell.setBackgroundColor(new Color(0, 102, 204)); // Azul más claro
        cell.setPadding(8);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);

        Font font = FontFactory.getFont(FontFactory.HELVETICA_BOLD);
        font.setColor(Color.WHITE);
        font.setSize(12);

        String[] headers = { "ID", "Factura", "Cliente", "Empleado", "Método", "Fecha", "Total" };

        for (String header : headers) {
            cell.setPhrase(new Phrase(header, font));
            table.addCell(cell);
        }
    }

    private void writeTableRow(PdfPTable table, Venta venta, boolean even) {
        Font fontData = FontFactory.getFont(FontFactory.HELVETICA);
        fontData.setSize(11);
        fontData.setColor(Color.BLACK);

        // Helper para celdas básica
        addCell(table, String.valueOf(venta.getId_venta()), fontData);
        addCell(table, venta.getNumero_factura() != null ? venta.getNumero_factura() : "-", fontData);
        addCell(table,
                venta.getCliente() != null ? venta.getCliente().getNombres() + " " + venta.getCliente().getApellidos()
                        : "N/A",
                fontData);
        addCell(table, venta.getEmpleado() != null ? venta.getEmpleado().getNombres() : "N/A", fontData);
        addCell(table, venta.getMetodo_pago() != null ? venta.getMetodo_pago() : "N/A", fontData);
        addCell(table, venta.getFecha_venta() != null ? venta.getFecha_venta().toString() : "-", fontData);
        addCell(table, venta.getTotal() != null ? "$" + venta.getTotal() : "$0.00", fontData);
    }

    private void addCell(PdfPTable table, String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setPadding(6);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        table.addCell(cell);
    }
}
