# RevXT-SS25-g03

## TASKS
- [ ] Add choice and inversion logic when receiving move from other player
- [ ] Check whether map files with windows line endings work or not
- [ ] randomize choice of bonus field (currently bomb + 1 is hardcoded)
- [ ] implement proper logic for special fields (currently only temporary calculations for testing)

## Compiling
Ant commands for compiling the client to a jar file `bin/client03.jar`:
```bash
ant clean
ant compile
```

## Running
Execute the client with the following command:
```bash
java -jar bin/client03.jar
```
Optionally command line parameters can be provided for the `IP` of the server as well as the `port`.
```
--- Available parameters ---

-i	The IP address of the server that the client connects to (default: localhost)
-p	The port of the server that the client connects to (default: 7777)
```