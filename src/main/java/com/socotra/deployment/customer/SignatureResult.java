package com.socotra.deployment.customer;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class SignatureResult {

    private Data data;

    @JsonProperty("isSuccess")
    private boolean isSuccess; // match "isSuccess" in JSON

    public SignatureResult() {
    }

    public SignatureResult(Data data, boolean isSuccess) {
        this.data = data;
        this.isSuccess = isSuccess;
    }

    public Data getData() {
        return data;
    }

    public void setData(Data data) {
        this.data = data;
    }

    @JsonProperty("isSuccess")
    public boolean isSuccess() {
        return isSuccess;
    }

    @JsonProperty("isSuccess")
    public void setSuccess(boolean success) {
        this.isSuccess = success;
    }

    @Override
    public String toString() {
        return "SignatureResult{"
                + "data=" + data
                + ", isSuccess=" + isSuccess
                + '}';
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Data {

        private List<EntityResult> entitiesResult;

        public Data() {
        }

        public Data(List<EntityResult> entitiesResult) {
            this.entitiesResult = entitiesResult;
        }

        public List<EntityResult> getEntitiesResult() {
            return entitiesResult;
        }

        public void setEntitiesResult(List<EntityResult> entitiesResult) {
            this.entitiesResult = entitiesResult;
        }

        @Override
        public String toString() {
            return "Data{"
                    + "entitiesResult=" + entitiesResult
                    + '}';
        }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class EntityResult {

        private String url;
        private String contentType;
        private String fileName;
        private boolean success;
        private String publicId;  // included in JSON

        public EntityResult() {
        }

        public EntityResult(String url, String contentType, String fileName, boolean success, String publicId) {
            this.url = url;
            this.contentType = contentType;
            this.fileName = fileName;
            this.success = success;
            this.publicId = publicId;
        }

        public String getUrl() {
            return url;
        }

        public void setUrl(String url) {
            this.url = url;
        }

        public String getContentType() {
            return contentType;
        }

        public void setContentType(String contentType) {
            this.contentType = contentType;
        }

        public String getFileName() {
            return fileName;
        }

        public void setFileName(String fileName) {
            this.fileName = fileName;
        }

        public boolean isSuccess() {
            return success;
        }

        public void setSuccess(boolean success) {
            this.success = success;
        }

        public String getPublicId() {
            return publicId;
        }

        public void setPublicId(String publicId) {
            this.publicId = publicId;
        }

        @Override
        public String toString() {
            return "EntityResult{"
                    + "url='" + url + '\''
                    + ", contentType='" + contentType + '\''
                    + ", fileName='" + fileName + '\''
                    + ", success=" + success
                    + ", publicId='" + publicId + '\''
                    + '}';
        }
    }
}
