package database;

import models.Block;

import java.util.ArrayList;

public class BlockchainManager {
    public static ArrayList<Block> blockchain = new ArrayList<>();

    public static void addVerifiedIdentityToChain(int userId, String documentHash) {
        String data = userId + ":" + documentHash;
        String prevHash = blockchain.isEmpty() ? "0" : blockchain.get(blockchain.size() - 1).hash;
        blockchain.add(new Block(data, prevHash));
        System.out.println("Block added! New blockchain size: " + blockchain.size());
    }

    // Optional method to print for verification during runtime
    public static void printChain() {
        for (int i = 0; i < blockchain.size(); i++) {
            Block b = blockchain.get(i);
            System.out.println("Block " + i + ": Data=" + b.data + ", PrevHash=" + b.previousHash + ", Hash=" + b.hash);
        }
    }
}
