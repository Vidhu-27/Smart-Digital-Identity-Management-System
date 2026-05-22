package database;

import models.Identity;
import utils.HashUtils;

public class VerificationService {
    
    public static VerificationResult processVerification(Identity identity, String actionStatus) {
        String finalStatus = actionStatus;
        String docUid = identity.getDocUid() != null ? identity.getDocUid() : "-";
        
        if ("APPROVED".equals(actionStatus)) {
            // Skip hash check for admin-issued docs (no physical file)
            if ("ISSUED_DIRECT".equals(identity.getDocumentPath())) {
                UserDAO.updateTrustScore(identity.getUserId(), 10);
                BlockchainManager.addVerifiedIdentityToChain(identity.getUserId(), identity.getDocumentHash());
            } else {
                String currentHash = HashUtils.generateFileHash(identity.getDocumentPath());
                if (currentHash == null || !currentHash.equals(identity.getDocumentHash())) {
                    finalStatus = "TAMPERED";
                    UserDAO.updateTrustScore(identity.getUserId(), -10);
                    ActivityLogDAO.logAction(identity.getUserId(), "TAMPERED", docUid, "SYSTEM");
                } else {
                    UserDAO.updateTrustScore(identity.getUserId(), 10);
                    BlockchainManager.addVerifiedIdentityToChain(identity.getUserId(), identity.getDocumentHash());
                    ActivityLogDAO.logAction(identity.getUserId(), "APPROVED", docUid, "admin");
                }
            }
        } else if ("REJECTED".equals(actionStatus)) {
            UserDAO.updateTrustScore(identity.getUserId(), -5);
            ActivityLogDAO.logAction(identity.getUserId(), "REJECTED", docUid, "admin");
        }

        boolean dbSuccess = IdentityDAO.updateStatus(identity.getId(), finalStatus);
        return new VerificationResult(dbSuccess, finalStatus);
    }
    
    public static class VerificationResult {
        public boolean success;
        public String statusApplied;
        
        public VerificationResult(boolean success, String statusApplied) {
            this.success = success;
            this.statusApplied = statusApplied;
        }
    }
}
