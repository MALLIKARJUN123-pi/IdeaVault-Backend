package com.ideavault.backend.service;

import java.io.ByteArrayInputStream;

public interface ExportService {
    ByteArrayInputStream exportToPdf(String email);
    ByteArrayInputStream exportToExcel(String email);
    ByteArrayInputStream exportToCsv(String email);
}
