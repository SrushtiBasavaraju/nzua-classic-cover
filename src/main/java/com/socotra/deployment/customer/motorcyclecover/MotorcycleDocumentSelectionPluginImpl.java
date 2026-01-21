package com.socotra.deployment.customer.motorcyclecover;
import com.socotra.deployment.customer.*;

import com.socotra.coremodel.DocumentConfig;
import com.socotra.coremodel.DocumentSelectionAction;
import com.socotra.deployment.customer.DocumentSelectionPlugin;
import com.socotra.deployment.customer.MarineTransitSegment;
import com.socotra.deployment.customer.MotorcycleCoverSegment;
import com.socotra.deployment.customer.RoadsideAssistanceExposure;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.stream.Collectors;

public class MotorcycleDocumentSelectionPluginImpl implements DocumentSelectionPlugin {

    private static final Logger logger = LoggerFactory.getLogger(MotorcycleDocumentSelectionPluginImpl.class);

    public Map<String, DocumentSelectionAction> selectDocuments(DocumentSelectionPlugin.MotorcycleCoverQuoteRequest request) {
        logger.info("Motorcycle Document Selection Start ---");
        RoadsideAssistanceExposure assistanceExposure = request.quote().roadsideAssistanceExposure();

             Map<String, DocumentSelectionAction> docs = request.documentConfigs().stream()
                     .collect(Collectors.toMap(
                             DocumentConfig::name,
                             docConfig -> ("RoadsideAssistancePolicyWording".equals(docConfig.name()) && assistanceExposure ==null
                                     ? DocumentSelectionAction.noChange
                                     : DocumentSelectionAction.generate)
                     ));

        logger.info("[Policy] Motorcycle Document Selection End ---");
        return docs;
    }

    public Map<String, DocumentSelectionAction> selectDocuments(DocumentSelectionPlugin.MotorcycleCoverRequest request) {
        logger.info("Motorcycle Document Selection Start ---");
        boolean assistanceExposureExists = request.segment().map(MotorcycleCoverSegment::roadsideAssistanceExposure).isPresent();

        Map<String, DocumentSelectionAction> docs = request.documentConfigs().stream()
                .collect(Collectors.toMap(
                        DocumentConfig::name,
                        docConfig -> ("RoadsideAssistancePolicyWording".equals(docConfig.name()) && !assistanceExposureExists
                                ? DocumentSelectionAction.noChange
                                : DocumentSelectionAction.generate)
                ));

        logger.info("[Policy] Motorcycle Document Selection End ---");
        return docs;
    }
}
