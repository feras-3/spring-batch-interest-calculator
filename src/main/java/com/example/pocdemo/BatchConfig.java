package com.example.pocdemo;

import javax.sql.DataSource;

import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.database.JdbcBatchItemWriter;
import org.springframework.batch.infrastructure.item.database.JdbcCursorItemReader;
import org.springframework.batch.infrastructure.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.batch.infrastructure.item.database.builder.JdbcCursorItemReaderBuilder;
import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;
import org.springframework.batch.infrastructure.item.file.FlatFileItemWriter;
import org.springframework.batch.infrastructure.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.batch.infrastructure.item.file.builder.FlatFileItemWriterBuilder;
import org.springframework.batch.infrastructure.item.file.transform.BeanWrapperFieldExtractor;
import org.springframework.batch.infrastructure.item.file.transform.DelimitedLineAggregator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class BatchConfig {


    @Bean
    public FlatFileItemReader<Card> csvReader() {
        return new FlatFileItemReaderBuilder<Card>()
                .name("csvReader")
                .resource(new ClassPathResource("MOCK_DATA.csv"))
                .linesToSkip(1)
                .delimited()
                .names("cardId", "firstName", "lastName", "balance", "interestRate")
                .fieldSetMapper(fieldSet -> {
                    Card card = new Card();
                    card.setCardId(fieldSet.readString("cardId"));
                    card.setFirstName(fieldSet.readString("firstName"));
                    card.setLastName(fieldSet.readString("lastName"));
                    card.setBalance(fieldSet.readDouble("balance"));
                    card.setInterestRate(fieldSet.readDouble("interestRate"));
                    return card;
                })
                .build();
    }

    @Bean
    public CardItemProcessor cardItemProcessor() {
        return new CardItemProcessor();
    }

    @Bean
    public JdbcBatchItemWriter<Card> dbWriter(DataSource dataSource) {
        return new JdbcBatchItemWriterBuilder<Card>()
                .dataSource(dataSource)
                .sql("INSERT INTO card (card_id, first_name, last_name, balance, interest_rate) " +
                     "VALUES (:cardId, :firstName, :lastName, :balance, :interestRate) " +
                     "ON CONFLICT (card_id) DO UPDATE SET " +
                     "first_name = EXCLUDED.first_name, last_name = EXCLUDED.last_name, " +
                     "balance = EXCLUDED.balance, interest_rate = EXCLUDED.interest_rate")
                .beanMapped()
                .build();
    }

    @Bean
    public Step applyInterestStep(JobRepository jobRepository, PlatformTransactionManager transactionManager,
                      FlatFileItemReader<Card> csvReader, CardItemProcessor cardItemProcessor,
                      JdbcBatchItemWriter<Card> dbWriter) {
        return new StepBuilder("applyInterestStep", jobRepository)
                .<Card, Card>chunk(10, transactionManager)
                .reader(csvReader)
                .processor(cardItemProcessor)
                .writer(dbWriter)
                .build();
    }


    @Bean
    public JdbcCursorItemReader<Card> dbReader(DataSource dataSource) {
        return new JdbcCursorItemReaderBuilder<Card>()
                .name("dbReader")
                .dataSource(dataSource)
                .sql("SELECT card_id, first_name, last_name, balance, interest_rate FROM card")
                .rowMapper((rs, rowNum) -> {
                    Card card = new Card();
                    card.setCardId(rs.getString("card_id"));
                    card.setFirstName(rs.getString("first_name"));
                    card.setLastName(rs.getString("last_name"));
                    card.setBalance(rs.getDouble("balance"));
                    card.setInterestRate(rs.getDouble("interest_rate"));
                    return card;
                })
                .build();
    }

    @Bean
    public FlatFileItemWriter<Card> csvWriter() {
        BeanWrapperFieldExtractor<Card> extractor = new BeanWrapperFieldExtractor<>();
        extractor.setNames(new String[]{"cardId", "firstName", "lastName", "balance", "interestRate"});

        DelimitedLineAggregator<Card> aggregator = new DelimitedLineAggregator<>();
        aggregator.setDelimiter(",");
        aggregator.setFieldExtractor(extractor);

        return new FlatFileItemWriterBuilder<Card>()
                .name("csvWriter")
                .resource(new FileSystemResource("output.csv"))
                .headerCallback(writer -> writer.write("cardId,first_name,last_name,balance,interestRate"))
                .lineAggregator(aggregator)
                .build();
    }

    @Bean
    public Step exportToCsvStep(JobRepository jobRepository, PlatformTransactionManager transactionManager,
                      JdbcCursorItemReader<Card> dbReader, FlatFileItemWriter<Card> csvWriter) {
        return new StepBuilder("exportToCsvStep", jobRepository)
                .<Card, Card>chunk(10, transactionManager)
                .reader(dbReader)
                .writer(csvWriter)
                .build();
    }

    @Bean
    public Job interestJob(JobRepository jobRepository, Step applyInterestStep, Step exportToCsvStep) {
        return new JobBuilder("interestJob", jobRepository)
                .start(applyInterestStep)
                .next(exportToCsvStep)
                .build();
    }
}
