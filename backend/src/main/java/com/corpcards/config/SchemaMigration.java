package com.corpcards.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@Order(1)
@RequiredArgsConstructor
public class SchemaMigration implements ApplicationRunner {

    private final JdbcTemplate jdbc;

    @Override
    public void run(ApplicationArguments args) {
        safeAlter("ALTER TABLE dispute_cases MODIFY COLUMN status VARCHAR(20) NOT NULL DEFAULT 'OPEN'",
                  "dispute_cases.status");
        safeAlter("ALTER TABLE card_requests MODIFY COLUMN status VARCHAR(30) NOT NULL DEFAULT 'DRAFT'",
                  "card_requests.status");
        safeAlter("ALTER TABLE card_transactions MODIFY COLUMN status VARCHAR(20) NOT NULL DEFAULT 'POSTED'",
                  "card_transactions.status");
        safeAlter("ALTER TABLE expense_reports MODIFY COLUMN status VARCHAR(20) NOT NULL DEFAULT 'DRAFT'",
                  "expense_reports.status");
        safeAlter("ALTER TABLE expense_lines MODIFY COLUMN status VARCHAR(20) NOT NULL DEFAULT 'DRAFT'",
                  "expense_lines.status");
        safeAlter("ALTER TABLE breaches MODIFY COLUMN disposition VARCHAR(20) NULL",
                  "breaches.disposition");
    }

    private void safeAlter(String sql, String target) {
        try {
            jdbc.execute(sql);
            log.info("Schema migration OK: {}", target);
        } catch (Exception e) {
            log.debug("Schema migration skipped ({}): {}", target, e.getMessage());
        }
    }
}
