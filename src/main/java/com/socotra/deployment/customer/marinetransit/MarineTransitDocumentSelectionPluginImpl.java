package com.socotra.deployment.customer.marinetransit;
import com.socotra.deployment.customer.*;

import com.socotra.coremodel.DocumentConfig;
import com.socotra.coremodel.DocumentSelectionAction;
import com.socotra.deployment.customer.DocumentSelectionPlugin;
import com.socotra.deployment.customer.MarineTransitSegment;
import com.socotra.deployment.customer.RoadsideAssistanceExposure;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class MarineTransitDocumentSelectionPluginImpl implements DocumentSelectionPlugin {

    private static final Logger logger = LoggerFactory.getLogger(MarineTransitDocumentSelectionPluginImpl.class);

//     public Map<String, DocumentSelectionAction> selectDocuments(DocumentSelectionPlugin.MarineTransitQuoteRequest request) {
//         logger.info("Marine Document Selection Start ---");
//         RoadsideAssistanceExposure assistanceExposure = request.quote().roadsideAssistanceExposure();

//         Map<String, DocumentSelectionAction> docs = request.documentConfigs().stream()
//                 .collect(Collectors.toMap(
//                         DocumentConfig::name,
//                         docConfig -> ("RoadsideAssistancePolicyWording".equals(docConfig.name()) && assistanceExposure == null
//                                 ? DocumentSelectionAction.noChange
//                                 : DocumentSelectionAction.generate)
//                 ));

//         logger.info("[Policy] Marine Document Selection End ---");
//         return docs;
//     }

//     public Map<String, DocumentSelectionAction> selectDocuments(DocumentSelectionPlugin.MarineTransitRequest request) {
//         logger.info("Marine Document Selection Start ---");
//         boolean assistanceExposureExists = request.segment().map(MarineTransitSegment::roadsideAssistanceExposure).isPresent();

//         Map<String, DocumentSelectionAction> docs = request.documentConfigs().stream()
//                 .collect(Collectors.toMap(
//                         DocumentConfig::name,
//                         docConfig -> ("RoadsideAssistancePolicyWording".equals(docConfig.name()) && !assistanceExposureExists
//                                 ? DocumentSelectionAction.noChange
//                                 : DocumentSelectionAction.generate)
//                 ));

//         logger.info("[Policy] Marine Document Selection End ---");
//         return docs;
//     }
}
