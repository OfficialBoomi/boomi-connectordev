package com.example.connector;

import com.boomi.common.rest.RestOperationConnection;
import com.boomi.connector.api.Operation;
import com.boomi.connector.api.OperationContext;
import com.boomi.connector.util.BaseConnector;

public class ExampleConnector extends BaseConnector {

    @Override
    protected Operation createExecuteOperation(OperationContext context) {
        return new ExampleExecuteOperation(new Connection(context));
    }

    /** The REST framework's timeout default is infinite. */
    static class Connection extends RestOperationConnection {

        private static final int CONNECT_TIMEOUT_MS = 30000;
        private static final int READ_TIMEOUT_MS = 60000;

        Connection(OperationContext context) {
            super(context);
        }

        @Override
        public int getConnectTimeout() {
            int timeout = super.getConnectTimeout();
            return timeout > 0 ? timeout : CONNECT_TIMEOUT_MS;
        }

        @Override
        public int getReadTimeout() {
            int timeout = super.getReadTimeout();
            return timeout > 0 ? timeout : READ_TIMEOUT_MS;
        }
    }
}
