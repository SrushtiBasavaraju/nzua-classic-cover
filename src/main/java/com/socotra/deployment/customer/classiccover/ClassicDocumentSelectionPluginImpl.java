package com.socotra.deployment.customer.classiccover;
import com.socotra.deployment.customer.*;

import com.socotra.coremodel.*;

import com.socotra.deployment.customer.ClassicCoverSegment;
import com.socotra.deployment.customer.DocumentSelectionPlugin;
import com.socotra.deployment.customer.MarineTransitSegment;
import com.socotra.deployment.customer.RoadsideAssistanceExposure;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collection;
import java.util.Map;
import java.util.List;
import java.util.stream.Collectors;

public class ClassicDocumentSelectionPluginImpl implements DocumentSelectionPlugin {

    private static final Logger logger = LoggerFactory.getLogger(ClassicDocumentSelectionPluginImpl.class);

    public Map<String, DocumentSelectionAction> selectDocuments(DocumentSelectionPlugin.ClassicCoverQuoteRequest request) {
        logger.info("Classic Document Selection Start ---");
        RoadsideAssistanceExposure assistanceExposure = request.quote().roadsideAssistanceExposure();

        Map<String, DocumentSelectionAction> docs = request.documentConfigs().stream()
                .collect(Collectors.toMap(
                        DocumentConfig::name,
                        docConfig -> {
                            String name = docConfig.name();
                            if ("RoadsideAssistancePolicyWording".equals(name) && assistanceExposure == null) {
                                return DocumentSelectionAction.noChange;
                            }

                            return DocumentSelectionAction.generate;
                        }
                ));

        logger.info("Classic Document Selection End ---");
        return docs;
    }

    public Map<String, DocumentSelectionAction> selectDocuments(DocumentSelectionPlugin.ClassicCoverRequest request) {
        logger.info("[Policy] Classic Document Selection Start ---");
        boolean assistanceExposureExists = request.segment().map(ClassicCoverSegment::roadsideAssistanceExposure).isPresent();

        Map<String, DocumentSelectionAction> docs = request.documentConfigs().stream()
                .collect(Collectors.toMap(
                        DocumentConfig::name,
                        docConfig -> {
                            String name = docConfig.name();
                            if ("RoadsideAssistancePolicyWording".equals(name) && !assistanceExposureExists) {
                                return DocumentSelectionAction.noChange;
                            }

                            return DocumentSelectionAction.generate;
                        }
                ));

        logger.info("[Policy] Classic Document Selection End ---");
        return docs;
    }
}
