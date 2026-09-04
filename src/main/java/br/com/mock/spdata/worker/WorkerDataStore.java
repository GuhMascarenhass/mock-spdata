package br.com.mock.spdata.worker;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicReference;

import org.springframework.stereotype.Component;

@Component
public class WorkerDataStore {

    private final AtomicReference<WorkerMessage> latest =
            new AtomicReference<>(WorkerMessage.empty());

    public void receive(String payload, String contentType, String remoteAddress) {
        latest.set(new WorkerMessage(
                Instant.now().toString(),
                contentType == null ? "" : contentType,
                remoteAddress == null ? "" : remoteAddress,
                payload == null ? "" : payload
        ));
    }

    public WorkerMessage getLatest() {
        return latest.get();
    }

    public void clear() {
        latest.set(WorkerMessage.empty());
    }

    public static class WorkerMessage {
        private final String receivedAt;
        private final String contentType;
        private final String remoteAddress;
        private final String payload;

        public WorkerMessage(
                String receivedAt,
                String contentType,
                String remoteAddress,
                String payload) {
            this.receivedAt = receivedAt;
            this.contentType = contentType;
            this.remoteAddress = remoteAddress;
            this.payload = payload;
        }

        public static WorkerMessage empty() {
            return new WorkerMessage("", "", "", "");
        }

        public String getReceivedAt() {
            return receivedAt;
        }

        public String getContentType() {
            return contentType;
        }

        public String getRemoteAddress() {
            return remoteAddress;
        }

        public String getPayload() {
            return payload;
        }
    }
}
