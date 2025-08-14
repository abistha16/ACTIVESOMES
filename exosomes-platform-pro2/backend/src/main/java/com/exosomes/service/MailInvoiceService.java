package com.exosomes.service;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import jakarta.mail.internet.MimeMessage;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
public class MailInvoiceService {
  @Autowired JavaMailSender mail;

  public void sendOrderConfirmation(String to, Long orderId, BigDecimal total, byte[] invoicePdf) {
    try{
      MimeMessage msg = mail.createMimeMessage();
      MimeMessageHelper h = new MimeMessageHelper(msg, true);
      h.setTo(to);
      h.setSubject("Order " + orderId + " Confirmation");
      h.setText("Thank you for your order. See attached invoice.");
      h.addAttachment("invoice-"+orderId+".pdf", new ByteArrayResource(invoicePdf));
      mail.send(msg);
    }catch(Exception ignored){}
  }

  public byte[] makeInvoicePdf(Long orderId, String companyName, List<Map<String,Object>> items, BigDecimal total){
    try{
      ByteArrayOutputStream out = new ByteArrayOutputStream();
      Document doc = new Document();
      PdfWriter.getInstance(doc, out);
      doc.open();
      doc.add(new Paragraph("Invoice #" + orderId));
      doc.add(new Paragraph("Company: " + companyName));
      doc.add(new Paragraph(" "));
      Table t = new Table(4);
      t.addCell("Product"); t.addCell("Qty"); t.addCell("Unit"); t.addCell("Line");
      for(Map<String,Object> it: items){
        t.addCell(String.valueOf(it.get("name")));
        t.addCell(String.valueOf(it.get("qty")));
        t.addCell(String.valueOf(it.get("unit")));
        t.addCell(String.valueOf(it.get("line")));
      }
      doc.add(t);
      doc.add(new Paragraph(" "));
      doc.add(new Paragraph("Total: $" + total));
      doc.close();
      return out.toByteArray();
    }catch(Exception e){
      return new byte[0];
    }
  }
}
