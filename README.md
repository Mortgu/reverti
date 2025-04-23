# RevXT-SS25-g03

## TASKS
- [ ] Add client inversion logic
- [ ] Add 2 phases to main function (PLAYING_PHASE, BOMB_PHASE)
- [ ] Add bomb handling (currently bomb strength 0 is sufficient)
- [ ] Check whether map files with windows line endings work or not
- [ ] randomize choice of bonus field (currently bomb + 1 is hardcoded)
- [ ] implement proper logic for special fields (currently only temporary calculations for testing)

## Compiling
Ant commands for compiling the client to a jar file `bin/client03.jar`:
```bash
ant clean
ant jar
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
