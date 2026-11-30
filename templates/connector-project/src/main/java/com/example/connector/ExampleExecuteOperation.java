package com.example.connector;

import java.io.InputStream;

import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;

import com.boomi.connector.api.ObjectData;
import com.boomi.connector.api.OperationResponse;
import com.boomi.connector.api.UpdateRequest;
import com.boomi.connector.util.BaseUpdateOperation;
import com.boomi.connector.util.PayloadUtil;
import com.boomi.connector.util.ResponseUtil;
import com.boomi.util.IOUtil;

public class ExampleExecuteOperation extends BaseUpdateOperation {

    public ExampleExecuteOperation(ExampleConnector.Connection connection) {
        super(connection);
    }

    @Override
    public ExampleConnector.Connection getConnection() {
        return (ExampleConnector.Connection) super.getConnection();
    }

    @Override
    protected void executeUpdate(UpdateRequest request, OperationResponse response) {
        ExampleConnector.Connection connection = getConnection();
        for (ObjectData input : request) {
            InputStream inputData = input.getData();
            try {
                HttpGet get = new HttpGet(connection.getUrl().toURI());
                // the context carries credentials and timeouts; never execute without it
                try (CloseableHttpResponse resp = connection.getHttpClient().execute(get, connection.getHttpContext())) {
                    int code = resp.getStatusLine().getStatusCode();
                    String message = resp.getStatusLine().getReasonPhrase();
                    HttpEntity entity = resp.getEntity();
                    if (entity == null) {
                        ResponseUtil.addEmptyResultWithHttpStatus(response, input, code, message);
                    } else {
                        // the payload reads the response stream as the platform consumes it; never buffer it first
                        ResponseUtil.addResultWithHttpStatus(response, input, code, message,
                                PayloadUtil.toPayload(entity.getContent()));
                    }
                }
            } catch (Exception e) {
                ResponseUtil.addExceptionFailure(response, input, e);
            } finally {
                IOUtil.closeQuietly(inputData);
            }
        }
    }
}
