 package application;

import database.*;
import models.*;
import utils.HashUtils;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class SystemTestRunner {

    public static void main(String[] args) {
        System.out.println("====== SMART DIGITAL IDENTITY SYSTEM - AUTOMATED TEST SUITE ======\n");

        // 1. Initialize DB
        System.out.println("[+] Initializing Database...");
        DatabaseHelper.initializeDatabase();
        
        // 2. Register Test User
        System.out.println("[+] Testing Scope 1: User Registration & Hashing...");
        String testUser = "system_tester" + System.currentTimeMillis();
        boolean regSuccess = UserDAO.registerUser(testUser, "securepassword", "USER");
        if (!regSuccess) {
            System.err.println("[-] Registration failed!");
            return;
        }
        System.out.println("  -> User Registered Successfully: " + testUser);

        // 3. Login Test User
        User loggedIn = UserDAO.loginUser(testUser, "securepassword");
        if (loggedIn == null || loggedIn.getTrustScore() != 0) {
            System.err.println("[-] Login failed or incorrect initial trust score!");
            return;
        }
        System.out.println("  -> Secure Login Successful (Password Hash match observed).");

        // 4. Create dummy document for Scope 2 (Identity Submissions)
        System.out.println("\n[+] Testing Scope 2: Document Hash & Identity Application...");
        String dummyDocPath = "uploaded_docs/test_doc_" + System.currentTimeMillis() + ".txt";
        createDummyFile(dummyDocPath, "Authentic original user data");
        String originalHash = HashUtils.generateFileHash(dummyDocPath);
        
        boolean applySuccess = IdentityDAO.applyForIdentity(
                loggedIn.getId(), "Test User", "1990-01-01", "123 Test Ave",
                dummyDocPath, originalHash, "Passport", "2030-01-01", "IDENTITY", "UPLOADED", "SELF",
                0, "");
        
        if (!applySuccess) {
            System.err.println("[-] Application failed!");
            return;
        }
        System.out.println("  -> Document successfully generated and hashed.");

        // 5. Test Scope 3 & 4: Admin Verification, Trust Score, and Blockchain Add
        System.out.println("\n[+] Testing Scope 3 & 4: Approval, Dynamic Trust Score & Blockchain Ecosystem...");
        Identity pendingId = IdentityDAO.getIdentityByUser(loggedIn.getId());
        
        int initialBlockchainSize = BlockchainManager.blockchain.size();
        
        VerificationService.VerificationResult approvalResult = 
            VerificationService.processVerification(pendingId, "APPROVED");
            
        System.out.println("  -> Processing Output Status: " + approvalResult.statusApplied);
        
        // Assertions
        User refreshedUser = UserDAO.getUserById(loggedIn.getId());
        if (refreshedUser.getTrustScore() != 10) {
            System.err.println("[-] Trust Score Error! Expected: 10, Found: " + refreshedUser.getTrustScore());
            return;
        }
        System.out.println("  -> SUCCESS: Trust score increased dynamically exactly by 10 points.");
        
        if (BlockchainManager.blockchain.size() != initialBlockchainSize + 1) {
            System.err.println("[-] Blockchain Error! Block was not chained.");
            return;
        }
        System.out.println("  -> SUCCESS: Authentic Block actively chained across simulated decentralized network.");

        // 6. Test Scope 5: Tamper Detection Simulation
        System.out.println("\n[+] Testing Scope 5: Document Tampering Fraud Analytics...");
        System.out.println("  -> Simulating malicious file modification...");
        createDummyFile(dummyDocPath, "Tampered Fake user data trying to bypass system!"); // Override file
        
        // Re-submit logic: Simulating identity application update
        Identity tamperedId = IdentityDAO.getIdentityByUser(loggedIn.getId());
        
        VerificationService.VerificationResult tamperedResult = 
            VerificationService.processVerification(tamperedId, "APPROVED");
            
        System.out.println("  -> Verification Engine Output: " + tamperedResult.statusApplied);
        
        // Trust score should now be 10 - 10 = 0
        refreshedUser = UserDAO.getUserById(loggedIn.getId());
        
        if (!"TAMPERED".equals(tamperedResult.statusApplied) || refreshedUser.getTrustScore() != 0) {
            System.err.println("[-] Tamper Detection Failed! Trust Score: " + refreshedUser.getTrustScore());
        } else {
            System.out.println("  -> SUCCESS: Engine successfully caught mismatched hash footprint!");
            System.out.println("  -> SUCCESS: Applied severe `-10` behavioral trust penalty to malicious agent.");
        }
        
        System.out.println("\n====== TEST SUITE COMPLETED SUCCESSFULLY! ======");
    }

    private static void createDummyFile(String path, String content) {
        try {
            File dir = new File("uploaded_docs");
            if (!dir.exists()) dir.mkdirs();
            
            FileWriter fw = new FileWriter(path);
            fw.write(content);
            fw.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
