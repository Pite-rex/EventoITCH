package reyes.itch.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import com.lowagie.text.Chunk;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.ColumnText;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfPageEventHelper;
import com.lowagie.text.pdf.PdfWriter;
import com.lowagie.text.pdf.draw.LineSeparator;

@Service
public class PdfBaseService {

	/** Quien llame a generar() escribe aquí el contenido del documento. */
	public interface ConstructorContenido {
		void escribir(Document documento) throws DocumentException, IOException;
	}

	public byte[] generar(String tituloEncabezado, ConstructorContenido contenido)
			throws DocumentException, IOException {
		Document documento = new Document(PageSize.LETTER, 50, 50, 100, 60);
		ByteArrayOutputStream salida = new ByteArrayOutputStream();
		PdfWriter writer = PdfWriter.getInstance(documento, salida);
		writer.setPageEvent(new PiePagina());

		documento.open();
		agregarEncabezado(documento, tituloEncabezado);
		contenido.escribir(documento);
		documento.close();
		return salida.toByteArray();
	}

	private void agregarEncabezado(Document documento, String titulo) throws DocumentException {
		PdfPTable tabla = new PdfPTable(3);
		tabla.setWidths(new float[] { 1, 3, 1 });
		tabla.setWidthPercentage(100);

		tabla.addCell(celdaLogo("static/assets/images/logo-tec.png"));

		Font fontInstitucion = new Font(Font.HELVETICA, 13, Font.BOLD);
		Font fontTitulo = new Font(Font.HELVETICA, 11, Font.NORMAL);
		Paragraph texto = new Paragraph();
		texto.add(new Chunk("INSTITUTO TECNOLÓGICO DE CHILPANCINGO\n", fontInstitucion));
		texto.add(new Chunk(titulo, fontTitulo));
		texto.setAlignment(Element.ALIGN_CENTER);

		PdfPCell celdaTexto = new PdfPCell();
		celdaTexto.addElement(texto);
		celdaTexto.setBorder(Rectangle.NO_BORDER);
		celdaTexto.setVerticalAlignment(Element.ALIGN_MIDDLE);
		tabla.addCell(celdaTexto);

		tabla.addCell(celdaLogo("static/assets/images/logo-itch.png"));

		documento.add(tabla);
		documento.add(new Chunk(new LineSeparator()));
		documento.add(new Paragraph(" "));
	}

	private PdfPCell celdaLogo(String rutaClasspath) {
		PdfPCell celda = new PdfPCell();
		celda.setBorder(Rectangle.NO_BORDER);
		celda.setHorizontalAlignment(Element.ALIGN_CENTER);
		celda.setVerticalAlignment(Element.ALIGN_MIDDLE);
		try {
			byte[] datos = new ClassPathResource(rutaClasspath).getInputStream().readAllBytes();
			Image logo = Image.getInstance(datos);
			logo.scaleToFit(70, 70);
			celda.addElement(logo);
		} catch (Exception ex) {
			celda.addElement(new Paragraph(" ")); // sin logo, no se rompe el PDF
		}
		return celda;
	}

	/** Pie de página con el nombre del sistema y el número de página. */
	private static class PiePagina extends PdfPageEventHelper {
		@Override
		public void onEndPage(PdfWriter writer, Document documento) {
			PdfContentByte cb = writer.getDirectContent();
			Font font = new Font(Font.HELVETICA, 8, Font.ITALIC);
			Phrase pie = new Phrase(
					"EventoITCH · Instituto Tecnológico de Chilpancingo · Página " + writer.getPageNumber(), font);
			ColumnText.showTextAligned(cb, Element.ALIGN_CENTER, pie, (documento.right() + documento.left()) / 2,
					documento.bottom() - 20, 0);
		}
	}
}
