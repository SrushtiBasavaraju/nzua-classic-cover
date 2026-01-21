package com.socotra.deployment.customer;

import com.socotra.coremodel.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collection;
import java.util.Map;
import java.util.List;
import java.util.stream.Collectors;

public class DocumentSelectionPluginImpl implements DocumentSelectionPlugin {

    /*
     *
     *   MOVED DOCUMENT SELECTION ON A PER-PRODUCT BASIS USE THIS AS REFERENCE
     *
     */

    // private static final Logger logger = LoggerFactory.getLogger(DocumentSelectionPluginImpl.class);
    // public Map<String, DocumentSelectionAction> selectDocuments(DocumentSelectionPlugin.ClassicCoverQuoteRequest request) {
    //     RoadsideAssistanceExposure assistanceExposure = request.quote().roadsideAssistanceExposure();
    //     boolean targaTourExists = request.quote()
    //             .classicVehicleExposures()
    //             .stream()
    //             .anyMatch(data -> {
    //                 if (data.classicFullCover() == null) {
    //                     return false;
    //                 }
    //                 return data.classicFullCover().optionalTargaTour() != null;
    //             });
    //     boolean trackDayExists = request.quote()
    //             .classicVehicleExposures()
    //             .stream()
    //             .anyMatch(data -> {
    //                 if (data.classicFullCover() == null) {
    //                     return false;
    //                 }
    //                 return data.classicFullCover().optionalTrackDay() != null;
    //             });
    //     Map<String, DocumentSelectionAction> docs = request.documentConfigs().stream()
    //             .collect(Collectors.toMap(
    //                     DocumentConfig::name,
    //                     docConfig -> {
    //                         String name = docConfig.name();
    //                         request.quote();
    //                         if ("RoadsideAssistancePolicyWording".equals(name) && assistanceExposure == null) {
    //                             return DocumentSelectionAction.noChange;
    //                         }
    //                         if ("TrackDayProposalForm".equals(name) && !targaTourExists && !trackDayExists) {
    //                             return DocumentSelectionAction.noChange;
    //                         }
    //                         return DocumentSelectionAction.generate;
    //                     }
    //             ));
    //     logger.info("Documents: {}", docs);
    //     logger.info("Documents: {}", request.quote());
    //     return docs;
    // }
    // public Map<String, DocumentSelectionAction> selectDocuments(DocumentSelectionPlugin.PrestigeCoverQuoteRequest request) {
    //     RoadsideAssistanceExposure assistanceExposure = request.quote().roadsideAssistanceExposure();
    //     Map<String, DocumentSelectionAction> docs = request.documentConfigs().stream()
    //             .collect(Collectors.toMap(
    //                     DocumentConfig::name,
    //                     docConfig -> ("RoadsideAssistancePolicyWording".equals(docConfig.name()) && assistanceExposure ==null
    //                             ? DocumentSelectionAction.noChange
    //                             : DocumentSelectionAction.generate)
    //             ));
    //     logger.info("Documents: {}", docs);
    //     return docs;
    // }
    // public Map<String, DocumentSelectionAction> selectDocuments(DocumentSelectionPlugin.MarineTransitQuoteRequest request) {
    //     RoadsideAssistanceExposure assistanceExposure = request.quote().roadsideAssistanceExposure();
    //     Map<String, DocumentSelectionAction> docs = request.documentConfigs().stream()
    //             .collect(Collectors.toMap(
    //                     DocumentConfig::name,
    //                     docConfig -> ("RoadsideAssistancePolicyWording".equals(docConfig.name()) && assistanceExposure ==null
    //                             ? DocumentSelectionAction.noChange
    //                             : DocumentSelectionAction.generate)
    //             ));
    //     logger.info("Documents: {}", docs);
    //     return docs;
    // }
    // public Map<String, DocumentSelectionAction> selectDocuments(DocumentSelectionPlugin.MotorcycleCoverQuoteRequest request) {
    //     RoadsideAssistanceExposure assistanceExposure = request.quote().roadsideAssistanceExposure();
    //     Map<String, DocumentSelectionAction> docs = request.documentConfigs().stream()
    //             .collect(Collectors.toMap(
    //                     DocumentConfig::name,
    //                     docConfig -> ("RoadsideAssistancePolicyWording".equals(docConfig.name()) && assistanceExposure ==null
    //                             ? DocumentSelectionAction.noChange
    //                             : DocumentSelectionAction.generate)
    //             ));
    //     logger.info("Documents: {}", docs);
    //     return docs;
    // }
}
