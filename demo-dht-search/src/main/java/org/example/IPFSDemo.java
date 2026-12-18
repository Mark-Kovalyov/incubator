package org.example;

import io.ipfs.api.IPFS;
import io.ipfs.api.MerkleNode;
import io.ipfs.api.NamedStreamable;
import io.ipfs.multihash.Multihash;


public class IPFSDemo {

    // IPFS link QmW895kszSeSpFQgkJXbqUjP2fo4A4sv6sZoQo3X7Z23dJ (40 chars) ==
    // https://bafybeidtvednh6uu2w3zmyjgd5molxo5n5guoz3yxnetfcbmnnvswufm5e.ipfs.dweb.link?filename=pmu-sharing-guidelines.pdf

    public static void main(String[] args) throws Exception {

        String hash = "QmW895kszSeSpFQgkJXbqUjP2fo4A4sv6sZoQo3X7Z23dJ";

        IPFS ipfs = new IPFS("/ip4/127.0.0.1/tcp/5001");

        //NamedStreamable.ByteArrayWrapper file = new NamedStreamable.ByteArrayWrapper("hello".getBytes());

        //MerkleNode response = ipfs.add(file).get(0);

        byte[] responce = ipfs.get(new Multihash(Multihash.Type.sha2_256, new byte[]{}));

        //System.out.println(response.hash);
    }
}
