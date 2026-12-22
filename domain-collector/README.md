# Domain collector

The main program reads `netapi_top1mln.csv` from the working directory. The
UTF-8 CSV must have `NetAPI_Rank` and `Domain` headers. Records are processed
concurrently, and SSL information is written to `ssl_info.jsonl`. On Ctrl+C,
the program stops workers and closes all output writers after active work
finishes; this can take time if a network operation is still in progress.

## Get DSA algorithms for a domain

```sh
echo | openssl s_client \
    -connect microsoft.com:443 \
    -servername microsoft.com 2>/dev/null |
openssl x509 -noout -text |
grep -E 'Signature Algorithm|Public Key Algorithm'
```

```
Signature Algorithm: sha384WithRSAEncryption
Public Key Algorithm: rsaEncryption
Signature Algorithm: sha384WithRSAEncryption
```

## SQlite

```
select domain,dsa_algorithms from domain_cache where error is null;

╭────────────────────────┬───────────────────────────────────────────────╮
│         domain         │                dsa_algorithms                 │
╞════════════════════════╪═══════════════════════════════════════════════╡
│ instagram.com          │ SHA256withRSA                                 │
│ microsoft.com          │ SHA384withRSA,SHA256withRSA                   │
│ github.com             │ SHA256withECDSA,SHA384withECDSA               │
│ office.com             │ SHA384withRSA                                 │
│ facebook.com           │ SHA256withRSA                                 │
│ live.com               │ SHA384withRSA                                 │
│ wikipedia.org          │ SHA384withECDSA,SHA256withRSA                 │
│ linkedin.com           │ SHA256withRSA                                 │
│ apple.com              │ SHA256withECDSA,SHA384withECDSA               │
│ amazon.com             │ SHA256withRSA                                 │
│ youtube.com            │ SHA256withECDSA,SHA384withECDSA,SHA256withRSA │
│ google.com             │ SHA256withECDSA,SHA384withECDSA,SHA256withRSA │
│ bing.com               │ SHA384withRSA                                 │
│ x.com                  │ SHA256withRSA                                 │
│ whatsapp.com           │ SHA256withRSA                                 │
│ pinterest.com          │ SHA256withRSA                                 │
│ t.me                   │ SHA256withRSA                                 │
│ cloud.microsoft        │ SHA384withRSA                                 │
│ reddit.com             │ SHA256withRSA                                 │
│ spotify.com            │ SHA256withRSA                                 │
│ adobe.com              │ SHA384withECDSA                               │
│ tiktok.com             │ SHA256withRSA                                 │
│ bit.ly                 │ SHA256withRSA                                 │
│ msn.com                │ SHA384withRSA                                 │
│ zoom.us                │ SHA256withRSA                                 │
│ nytimes.com            │ SHA256withRSA                                 │
│ googletagmanager.com   │ SHA256withECDSA,SHA384withECDSA,SHA256withRSA │
```