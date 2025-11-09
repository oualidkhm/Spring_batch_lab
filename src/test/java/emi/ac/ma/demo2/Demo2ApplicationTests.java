package emi.ac.ma.demo2;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.batch.core.*;
import org.springframework.batch.test.JobLauncherTestUtils;
import org.springframework.batch.test.JobRepositoryTestUtils;
import org.springframework.batch.test.context.SpringBatchTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.jdbc.JdbcTestUtils;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@SpringBatchTest
@SpringBootTest
class Demo2ApplicationTests {
    @Autowired
    private JdbcTemplate jdbcTemplate;
    @Autowired
    private JobLauncherTestUtils jobLauncherTestUtils;

    @Autowired
    private JobRepositoryTestUtils jobRepositoryTestUtils;

    @BeforeEach
    void setUp() {
        // Nettoyer les exécutions précédentes du job avant chaque test
         this.jobRepositoryTestUtils.removeJobExecutions();
         JdbcTestUtils.deleteFromTables(this.jdbcTemplate, "BILLING_DATA");
    }

    @Test
    void testJobExecution() throws Exception {
        JobParameters jobParameters = new JobParametersBuilder()
                .addString("input.file", "input/billing-2023-03.csv")
                .addString("output.file", "output/billing-report-2023-01.csv")
                .addJobParameter("data.year",2023, Integer.class)
                .addJobParameter("data.month",1, Integer.class)
                .toJobParameters();
        JobExecution jobExecution = this.jobLauncherTestUtils.launchJob(jobParameters);

        Assertions.assertEquals(ExitStatus.COMPLETED, jobExecution.getExitStatus());
        Assertions.assertTrue(Files.exists(Paths.get("staging","billing-2023-01.csv")));
        Assertions.assertEquals(1000, JdbcTestUtils.countRowsInTable(jdbcTemplate,"BILLING_DATA"));


        Path billinReport=Paths.get("staging","billing-2023-01.csv");
        Assertions.assertTrue(Files.exists(billinReport));
        Assertions.assertEquals(781,Files.lines(billinReport).count());
    }
}
