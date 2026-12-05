package com.github.marschall.hibernate.merge.demo.configuration;

import java.util.List;
import java.util.Properties;

import javax.sql.DataSource;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;

import net.ttddyy.dsproxy.ExecutionInfo;
import net.ttddyy.dsproxy.QueryInfo;
import net.ttddyy.dsproxy.listener.logging.DefaultQueryLogEntryCreator;
import net.ttddyy.dsproxy.listener.logging.SLF4JLogLevel;
import net.ttddyy.dsproxy.listener.logging.SLF4JQueryLoggingListener;
import net.ttddyy.dsproxy.support.ProxyDataSourceBuilder;
import oracle.jdbc.OracleConnection;
import oracle.jdbc.OracleConnection.ConnectionValidation;

@Configuration
public class OracleConfiguration {

  @Bean
  public DataSource dataSource() {
    SingleConnectionDataSource dataSource = new SingleConnectionDataSource();
    dataSource.setSuppressClose(true);
    dataSource.setUrl("jdbc:oracle:thin:@localhost:1521/FREEPDB1");
    dataSource.setUsername("devuser");
    dataSource.setPassword("devpass");
    Properties connectionProperties = new Properties();
    connectionProperties.setProperty(OracleConnection.CONNECTION_PROPERTY_DEFAULT_CONNECTION_VALIDATION, ConnectionValidation.SOCKET.name());
    dataSource.setConnectionProperties(connectionProperties);
    return wrapWithLogging(dataSource, "oson-test");
  }

  private static DataSource wrapWithLogging(DataSource dataSource, String name) {

    SLF4JQueryLoggingListener loggingListener = new SLF4JQueryLoggingListener();
    loggingListener.setWriteDataSourceName(false);
    loggingListener.setWriteConnectionId(false);
    loggingListener.setWriteIsolation(false);
    loggingListener.setQueryLogEntryCreator(new SimpleQueryLogEntryCreator());
    loggingListener.setLogLevel(SLF4JLogLevel.INFO);
    return ProxyDataSourceBuilder
        .create(dataSource)
        .name(name)
        .listener(loggingListener)
        .build();
  }
  
  static final class SimpleQueryLogEntryCreator extends DefaultQueryLogEntryCreator {

    @Override
    public String getLogEntry(ExecutionInfo execInfo, List<QueryInfo> queryInfoList, boolean writeDataSourceName,
        boolean writeConnectionId, boolean writeIsolation) {
      StringBuilder sb = new StringBuilder();

      writeQueriesEntry(sb, execInfo, queryInfoList);

      return sb.toString();
    }

  }
  
}
