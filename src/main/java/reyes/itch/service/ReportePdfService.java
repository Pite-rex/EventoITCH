package reyes.itch.service;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.springframework.stereotype.Service;
import com.lowagie.text.Chunk;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import reyes.itch.service.ReporteService.DetalleEstudiante;
import reyes.itch.service.ReporteService.ResumenEvento;

@Service
public class ReportePdfService {

	private final PdfBaseService pdfBaseService;
	private static final DateTimeFormatter F = DateTimeFormatter.ofPattern("dd/MM/yyyy");

	public ReportePdfService(PdfBaseService pdfBaseService) {
		this.pdfBaseService = pdfBaseService;
	}

	public byte[] generar(LocalDate desde, LocalDate hasta, String eventoNombre, List<ResumenEvento> resumen,
			List<DetalleEstudiante> detalle, long total) throws DocumentException, IOException {

		return pdfBaseService.generar("Reporte de asistencia", documento -> {
			Font normal = new Font(Font.HELVETICA, 11);
			Font negritas = new Font(Font.HELVETICA, 11, Font.BOLD);

			Paragraph filtros = new Paragraph();
			filtros.setLeading(16f);
			filtros.add(new Chunk("Filtros aplicados: ", negritas));
			String rango = (desde != null ? "desde " + desde.format(F) : "")
					+ (hasta != null ? " hasta " + hasta.format(F) : "");
			filtros.add(new Chunk((rango.isBlank() ? "todas las fechas" : rango.trim())
					+ (eventoNombre != null ? " · evento: " + eventoNombre : " · todos los eventos"), normal));
			documento.add(filtros);
			documento.add(new Paragraph("Generado: " + LocalDate.now().format(F), normal));
			documento.add(new Paragraph(" "));

			// Tabla resumen por evento
			documento.add(new Paragraph("Resumen por evento", negritas));
			PdfPTable tablaResumen = new PdfPTable(2);
			tablaResumen.setWidthPercentage(100);
			tablaResumen.setWidths(new float[] { 4, 1 });
			tablaResumen.addCell(celdaEncabezado("Evento"));
			tablaResumen.addCell(celdaEncabezado("Asistencias"));
			for (ResumenEvento r : resumen) {
				tablaResumen.addCell(celda(r.getTitulo()));
				tablaResumen.addCell(celda(String.valueOf(r.getTotalAsistencias())));
			}
			documento.add(tablaResumen);
			documento.add(new Paragraph(" "));
			documento.add(new Paragraph("Total general: " + total, negritas));

			// Detalle por estudiante (solo si se eligió un evento)
			if (detalle != null && !detalle.isEmpty()) {
				documento.add(new Paragraph(" "));
				documento.add(new Paragraph("Detalle de estudiantes (" + eventoNombre + ")", negritas));
				PdfPTable tablaDetalle = new PdfPTable(3);
				tablaDetalle.setWidthPercentage(100);
				tablaDetalle.setWidths(new float[] { 3, 2, 1 });
				tablaDetalle.addCell(celdaEncabezado("Estudiante"));
				tablaDetalle.addCell(celdaEncabezado("No. control"));
				tablaDetalle.addCell(celdaEncabezado("Días asistidos"));
				for (DetalleEstudiante d : detalle) {
					tablaDetalle.addCell(celda(d.getNombreCompleto()));
					tablaDetalle.addCell(celda(d.getNumeroControl()));
					tablaDetalle.addCell(celda(String.valueOf(d.getDiasAsistidos())));
				}
				documento.add(tablaDetalle);
			}
		});
	}

	private PdfPCell celdaEncabezado(String texto) {
		PdfPCell c = new PdfPCell(new Paragraph(texto, new Font(Font.HELVETICA, 10, Font.BOLD)));
		c.setBackgroundColor(new java.awt.Color(230, 230, 230));
		c.setPadding(5);
		return c;
	}

	private PdfPCell celda(String texto) {
		PdfPCell c = new PdfPCell(new Paragraph(texto == null ? "" : texto, new Font(Font.HELVETICA, 10)));
		c.setPadding(5);
		return c;
	}
}