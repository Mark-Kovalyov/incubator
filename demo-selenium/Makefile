screenshot-ff:
	mvn clean compile exec:java -Dexec.mainClass="enot.firefox.Screenshot"

screenshot-ch:
	mvn clean compile exec:java -Dexec.mainClass="enot.chrome.Screenshot"

run-ff: check-ff
	mvn clean compile exec:java -Dexec.mainClass="enot.firefox.DemoFirefox"

run-ch: check-ch
	mvn clean compile exec:java -Dexec.mainClass="enot.chrome.DemoChrome"

install:
	sudo apt install chromium

check-ff:
	firefox --version

check-ch:
	chromium --version
