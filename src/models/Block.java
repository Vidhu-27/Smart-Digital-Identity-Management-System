package models;

import utils.HashUtils;

public class Block {
    public String data;
    public String previousHash;
    public String hash;

    public Block(String data, String previousHash) {
        this.data = data;
        this.previousHash = previousHash;
        this.hash = generateHash();
    }

    public String generateHash() {
        return HashUtils.generateStringHash(data + previousHash);
    }
}
