package com.example.employee.service;

import com.example.employee.entity.User;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;

@Service
public class EmailService {

    private static final String FILE_PATH = "D:/tamil/emails.xlsx";

    @Autowired
    private JavaMailSender javaMailSender;

    public void sendConfirmationEmail(User user) throws MessagingException {
        String subject = "Account Verified";
        String body = "Hello " + user.getUsername() +
                ", your account has been successfully verified!";

        MimeMessage mimeMessage = javaMailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true);

        helper.setTo(user.getEmail());
        helper.setSubject(subject);
        helper.setText(body, true);

        javaMailSender.send(mimeMessage);
        logEmailToExcel(user, subject);
    }

    private void logEmailToExcel(User user, String subject) {
        try {
            Workbook workbook;
            Sheet sheet;
            try (FileInputStream fis = new FileInputStream(FILE_PATH))
            {
                workbook = new XSSFWorkbook(fis);
                sheet = workbook.getSheetAt(0);
            }
            catch (IOException e)
            {
                workbook = new XSSFWorkbook();
                sheet = workbook.createSheet("Emails");
                Row header = sheet.createRow(0);
                header.createCell(0).setCellValue("Username");
                header.createCell(1).setCellValue("Email");
                header.createCell(2).setCellValue("Subject");
                header.createCell(3).setCellValue("Timestamp");
            }
            int lastRow = sheet.getLastRowNum();
            Row row = sheet.createRow(lastRow + 1);
            row.createCell(0).setCellValue(user.getUsername());
            row.createCell(1).setCellValue(user.getEmail());
            row.createCell(2).setCellValue(subject);
            row.createCell(3).setCellValue(LocalDateTime.now().toString());
            try (FileOutputStream fos = new FileOutputStream(FILE_PATH))
            {
                workbook.write(fos);
            }
            workbook.close();
        }
        catch (IOException e)
        {
            e.printStackTrace();
        }
    }

}
