package Institucional;
import java.io.*;import java.nio.charset.StandardCharsets;import java.util.*;import java.math.*;import java.awt.Color;
import com.lowagie.text.*;import com.lowagie.text.pdf.*;

/** CSV defensivo y PDF Unicode generado desde datos, sin HTML ni documentos externos. */
public final class ExportadorReportes{
 private ExportadorReportes(){ }
 public static String celdaCsv(Object value){
  String s=value==null?"":String.valueOf(value);if(!(value instanceof Number)){
   String relevant=s.replaceAll("^[\\s\\p{Cntrl}]+","");if((!relevant.isEmpty()&&"=+@-".indexOf(relevant.charAt(0))>=0)||s.matches("0[0-9]+"))s="'"+s;
  }return "\""+s.replace("\"","\"\"")+"\"";
 }
 private static void csvLine(StringBuilder out,Object... row){for(int i=0;i<row.length;i++){if(i>0)out.append(',');out.append(celdaCsv(row[i]));}out.append("\r\n");}
 public static byte[] csv(Reporte r){StringBuilder out=new StringBuilder("\uFEFF");csvLine(out,r.getInstitucion().get("nombre"));csvLine(out,r.getTitulo());csvLine(out,"Generado en America/Lima",r.getGenerado());csvLine(out,"Carácter",r.isProvisional()?"REPORTE PROVISIONAL":r.getCodigo().equals("BOLETA")?"BOLETA DEFINITIVA - AÑO CERRADO":"Resultados registrados; ver columna de tipo");for(Map.Entry<String,String> f:r.getFiltros().entrySet())csvLine(out,f.getKey(),f.getValue());csvLine(out,"");csvLine(out,r.getColumnas().toArray());for(java.util.List<Object> row:r.getFilas())csvLine(out,row.toArray());csvLine(out,"Total de filas",r.getTotal());csvLine(out,"Documento de gestión institucional. No es certificado oficial del MINEDU.");return out.toString().getBytes(StandardCharsets.UTF_8);}
 private static BaseFont base()throws IOException,DocumentException{
  try(InputStream in=ExportadorReportes.class.getResourceAsStream("/font-fallback/LiberationSans-Regular.ttf")){
   if(in==null)throw new IOException("Fuente PDF no disponible.");ByteArrayOutputStream bytes=new ByteArrayOutputStream();byte[] b=new byte[8192];int n;while((n=in.read(b))!=-1)bytes.write(b,0,n);return BaseFont.createFont("LiberationSans.ttf",BaseFont.IDENTITY_H,BaseFont.EMBEDDED,false,bytes.toByteArray(),null);
  }
 }
 private static String text(Object value,BaseFont font){if(value==null)return "-";StringBuilder b=new StringBuilder();String s=String.valueOf(value);s.codePoints().forEach(cp->{if(cp=='\n'||cp=='\r'||cp=='\t'||font.charExists(cp))b.appendCodePoint(cp);else b.append("[U+").append(Integer.toHexString(cp).toUpperCase(Locale.ROOT)).append(']');});return b.toString();}
 public static byte[] pdf(Reporte r)throws IOException,DocumentException{
  BaseFont base=base();boolean landscape=r.getColumnas().size()>6;Document doc=new Document(landscape?PageSize.A4.rotate():PageSize.A4,34,34,44,46);ByteArrayOutputStream bytes=new ByteArrayOutputStream();PdfWriter writer=PdfWriter.getInstance(doc,bytes);writer.setPageEvent(new Footer(base));
  doc.addTitle(r.getTitulo());doc.addCreator("EduGestión Secundaria");doc.open();Font title=new Font(base,15,Font.BOLD,new Color(20,43,75)),normal=new Font(base,9),small=new Font(base,8);
  doc.add(new Paragraph(text(r.getInstitucion().get("nombre"),base),title));doc.add(new Paragraph(text(r.getTitulo(),base),new Font(base,12,Font.BOLD)));
  for(String key:Arrays.asList("codigo_modular","direccion","telefono","correo","director")){Object value=r.getInstitucion().get(key);if(value!=null&&!value.toString().isEmpty())doc.add(new Paragraph(text(key+": "+value,base),small));}
  doc.add(new Paragraph("Generado: "+r.getGenerado()+" (America/Lima)",small));
  for(Map.Entry<String,String> f:r.getFiltros().entrySet())doc.add(new Paragraph(text(f.getKey()+": "+f.getValue(),base),small));
  doc.add(new Paragraph(r.isProvisional()?"REPORTE PROVISIONAL - No implica cierre del año académico.":r.getCodigo().equals("BOLETA")?"BOLETA DEFINITIVA - AÑO CERRADO.":"Resultados registrados; distinguir provisionales y oficiales en cada fila.",new Font(base,9,Font.BOLD)));
  Paragraph notice=new Paragraph("Documento de gestión institucional. No es certificado oficial del MINEDU. '-' indica dato o resultado no registrado, nunca nota cero.",small);notice.setSpacingAfter(12);doc.add(notice);
  int columns=r.getColumnas().size();PdfPTable table=new PdfPTable(columns);table.setWidthPercentage(100);table.setHeaderRows(1);table.setSplitRows(true);table.setSplitLate(false);float size=columns>10?7:9;
  for(String heading:r.getColumnas()){PdfPCell cell=new PdfPCell(new Phrase(text(heading,base),new Font(base,size,Font.BOLD,Color.WHITE)));cell.setBackgroundColor(new Color(20,43,75));cell.setPadding(5);table.addCell(cell);}
  int index=0;for(java.util.List<Object> row:r.getFilas()){for(Object value:row){PdfPCell cell=new PdfPCell(new Phrase(text(value,base),new Font(base,size)));cell.setPadding(4);cell.setBorderColor(new Color(214,224,235));if(index%2==1)cell.setBackgroundColor(new Color(245,248,252));table.addCell(cell);}index++;}
  if(r.getFilas().isEmpty()){PdfPCell cell=new PdfPCell(new Phrase("No hay registros que correspondan a los filtros autorizados.",normal));cell.setColspan(columns);cell.setPadding(12);table.addCell(cell);}doc.add(table);Paragraph total=new Paragraph("Total de filas: "+r.getTotal(),normal);total.setSpacingBefore(10);doc.add(total);doc.close();return bytes.toByteArray();
 }
 private static final class Footer extends PdfPageEventHelper{
  final BaseFont base;PdfTemplate total;Footer(BaseFont b){base=b;}
  @Override public void onOpenDocument(PdfWriter w,Document d){total=w.getDirectContent().createTemplate(35,12);}
  @Override public void onEndPage(PdfWriter w,Document d){PdfContentByte cb=w.getDirectContent();float x=d.getPageSize().getWidth()-130;cb.beginText();cb.setFontAndSize(base,8);cb.setTextMatrix(x,24);cb.showText("Página "+w.getPageNumber()+" de ");cb.endText();cb.addTemplate(total,x+70,24);}
  @Override public void onCloseDocument(PdfWriter w,Document d){total.beginText();total.setFontAndSize(base,8);total.setTextMatrix(0,0);total.showText(String.valueOf(w.getPageNumber()-1));total.endText();}
 }
}
