package com.xxxy.zjx.servlet;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

@WebServlet("/upload/image")
@MultipartConfig(maxFileSize = 5 * 1024 * 1024, maxRequestSize = 5 * 1024 * 1024)
public class ImageUploadServlet extends HttpServlet {

    private static final String UPLOAD_DIR = "picture";

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json;charset=utf-8");
        resp.setHeader("Access-Control-Allow-Origin", "*");
        resp.setHeader("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        resp.setHeader("Access-Control-Allow-Headers", "*");

        if ("OPTIONS".equalsIgnoreCase(req.getMethod())) {
            resp.setStatus(200);
            return;
        }

        Map<String, Object> result = new HashMap<>();

        try {
            Part part = req.getPart("file");
            if (part == null) {
                result.put("code", 400);
                result.put("msg", "请选择要上传的文件");
                resp.getWriter().write(new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(result));
                return;
            }

            String fileName = part.getSubmittedFileName();
            if (fileName == null || !fileName.toLowerCase().matches(".*\\.(jpg|jpeg|png|gif)$")) {
                result.put("code", 400);
                result.put("msg", "仅支持jpg、jpeg、png、gif格式的图片");
                resp.getWriter().write(new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(result));
                return;
            }

            String newFileName = System.currentTimeMillis() + "_" + fileName;

            String runtimePath = getServletContext().getRealPath("/") + UPLOAD_DIR;
            File runtimeDir = new File(runtimePath);
            if (!runtimeDir.exists()) {
                runtimeDir.mkdirs();
            }
            String runtimeFilePath = runtimePath + File.separator + newFileName;
            
            InputStream inputStream = part.getInputStream();
            FileOutputStream fos = new FileOutputStream(runtimeFilePath);
            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                fos.write(buffer, 0, bytesRead);
            }
            fos.close();
            inputStream.close();

            String projectRoot = System.getProperty("user.dir");
            String sourcePath = projectRoot + File.separator + "src" + File.separator + "main" + File.separator + "webapp" + File.separator + UPLOAD_DIR;
            File sourceDir = new File(sourcePath);
            if (!sourceDir.exists()) {
                sourceDir.mkdirs();
            }
            String sourceFilePath = sourcePath + File.separator + newFileName;
            
            File sourceFile = new File(sourceFilePath);
            if (sourceFile.exists()) {
                sourceFile.delete();
            }
            
            InputStream is = new java.io.FileInputStream(runtimeFilePath);
            FileOutputStream fos2 = new FileOutputStream(sourceFilePath);
            byte[] buffer2 = new byte[1024];
            int bytesRead2;
            while ((bytesRead2 = is.read(buffer2)) != -1) {
                fos2.write(buffer2, 0, bytesRead2);
            }
            fos2.close();
            is.close();

            result.put("code", 200);
            result.put("msg", "上传成功");
            result.put("data", newFileName);
        } catch (Exception e) {
            e.printStackTrace();
            result.put("code", 500);
            result.put("msg", "上传失败：" + e.getMessage());
        }

        resp.getWriter().write(new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(result));
    }
}
