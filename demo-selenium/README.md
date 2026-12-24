# Status

|Driver  |Status|Where|
|--------|------|-----|
|Firefox |Works |/usr/bin/firefox
|Chromium|Error |/snap/bin/chromium

```
firefox --version
Mozilla Firefox 156.0


```

## Chromium test



```aiignore
$ /usr/bin/chromium-browser \
    --headless=new \
    --no-sandbox \
    --disable-dev-shm-usage \
    --window-size=1280,720 \
    --screenshot=/tmp/test.png \
    https://www.google.com
32027 bytes written to file /tmp/test.png
```


```

```