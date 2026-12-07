package hu.nye.rushhour.persistence;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import hu.nye.rushhour.businesslogic.BoardService;
import hu.nye.rushhour.model.Board;
import hu.nye.rushhour.model.HeroCar;
import hu.nye.rushhour.model.ObstacleVehicle;
import hu.nye.rushhour.model.Orientation;
import hu.nye.rushhour.model.Position;
import hu.nye.rushhour.model.SavedGame;
import hu.nye.rushhour.model.Vehicle;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class FileService {
    private static final Logger LOGGER = LoggerFactory.getLogger(FileService.class);
    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final List<String> DEFAULT_BOARD_FILES = List.of(
            "board1.txt",
            "board2.txt",
            "board3.txt"
    );
    private final Random random = new Random();

    public Board loadRandomBoard() {
        String chosenFile = DEFAULT_BOARD_FILES.get(random.nextInt(DEFAULT_BOARD_FILES.size()));
        LOGGER.info("Kivalasztott veletlenszeru palya: {}", chosenFile);
        System.out.println("Sorsolt palya betoltese: " + chosenFile);
        return loadInitialBoard(chosenFile);
    }


    public Board loadFromTextFile(String path) {
        File file = new File(path);
        if (!file.exists()) {
            LOGGER.warn("Fajl nem talalhato: {}", path);
            return null;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file, StandardCharsets.UTF_8))) {
            return parseReader(reader);
        } catch (Exception e) {
            LOGGER.error("Hiba a szovegfajl beolvasasakor: {}", path, e);
            return null;
        }
    }

    public Board loadInitialBoard(String resourceOrFilePath) {
        File external = new File(resourceOrFilePath);
        if (external.exists()) {
            Board fromFile = loadFromTextFile(resourceOrFilePath);
            if (fromFile != null) {
                return fromFile;
            }
            LOGGER.warn("A fajl nem olvashato, indulas alapertelmezett palyarol: {}", resourceOrFilePath);
            return BoardService.getStarterBoard();
        }
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(resourceOrFilePath)) {
            if (is != null) {
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                    return parseReader(reader);
                }
            }
        } catch (Exception e) {
            LOGGER.warn("Nem sikerult betolteni a classpath eroforrast: {}", resourceOrFilePath);
        }
        LOGGER.warn("Nem talalhato a palya ({}), indulas alapertelmezett palyarol.", resourceOrFilePath);
        return BoardService.getStarterBoard();
    }

    private Board parseReader(BufferedReader reader) throws IOException {
        String[] dims = reader.readLine().trim().split("\\s+");
        int rows = Integer.parseInt(dims[0]);
        int cols = Integer.parseInt(dims[1]);

        String[] exitAStr = reader.readLine().trim().split("\\s+");
        Position exitA = new Position(Integer.parseInt(exitAStr[0]), Integer.parseInt(exitAStr[1]));

        String[] exitBStr = reader.readLine().trim().split("\\s+");
        Position exitB = new Position(Integer.parseInt(exitBStr[0]), Integer.parseInt(exitBStr[1]));

        List<Vehicle> vehicles = new ArrayList<>();
        String line;
        while ((line = reader.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty()) {
                continue;
            }
            String[] parts = line.split("\\s+");
            String type = parts[0];
            char id = parts[1].charAt(0);
            int r = Integer.parseInt(parts[2]);
            int c = Integer.parseInt(parts[3]);
            int len = Integer.parseInt(parts[4]);
            Orientation orientation = Orientation.valueOf(parts[5]);

            if ("HERO".equalsIgnoreCase(type)) {
                vehicles.add(new HeroCar(id, new Position(r, c), len, orientation));
            } else {
                vehicles.add(new ObstacleVehicle(id, new Position(r, c), len, orientation));
            }
        }
        return new Board(rows, cols, exitA, exitB, vehicles, true);
    }

    public boolean saveToTextFile(Board board, String path) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(path, StandardCharsets.UTF_8))) {
            writer.write(board.getRows() + " " + board.getCols() + "\n");
            writer.write(board.getExitA().getRow() + " " + board.getExitA().getCol() + "\n");
            writer.write(board.getExitB().getRow() + " " + board.getExitB().getCol() + "\n");
            for (Vehicle v : board.getVehicles()) {
                String type = v.isHero() ? "HERO" : "OBSTACLE";
                writer.write(String.format("%s %c %d %d %d %s%n",
                        type, v.getId(), v.getPosition().getRow(), v.getPosition().getCol(),
                        v.getLength(), v.getOrientation().name()));
            }
            return true;
        } catch (IOException e) {
            LOGGER.error("Hiba a szovegfajlba menteskor", e);
            return false;
        }
    }

    public boolean saveToJsonFile(Board board, String playerName, String path) {
        try {
            ObjectNode root = objectMapper.createObjectNode();
            root.put("playerName", playerName);
            root.put("rows", board.getRows());
            root.put("cols", board.getCols());
            root.put("exitARow", board.getExitA().getRow());
            root.put("exitACol", board.getExitA().getCol());
            root.put("exitBRow", board.getExitB().getRow());
            root.put("exitBCol", board.getExitB().getCol());
            root.put("humanOnMove", board.isHumanOnMove());

            ArrayNode vehiclesNode = root.putArray("vehicles");
            for (Vehicle v : board.getVehicles()) {
                ObjectNode vNode = vehiclesNode.addObject();
                vNode.put("type", v.isHero() ? "HERO" : "OBSTACLE");
                vNode.put("id", String.valueOf(v.getId()));
                vNode.put("row", v.getPosition().getRow());
                vNode.put("col", v.getPosition().getCol());
                vNode.put("length", v.getLength());
                vNode.put("orientation", v.getOrientation().name());
            }
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(new File(path), root);
            return true;
        } catch (IOException e) {
            LOGGER.error("Hiba a JSON mentes soran", e);
            return false;
        }
    }


    public SavedGame loadFromJsonFile(String path) {
        File file = new File(path);
        if (!file.exists()) {
            LOGGER.warn("A JSON fajl nem talalhato: {}", path);
            return null;
        }
        try {
            JsonNode root = objectMapper.readTree(file);
            String playerName = root.hasNonNull("playerName") ? root.get("playerName").asText() : null;
            int rows = root.get("rows").asInt();
            int cols = root.get("cols").asInt();
            Position exitA = new Position(root.get("exitARow").asInt(), root.get("exitACol").asInt());
            Position exitB = new Position(root.get("exitBRow").asInt(), root.get("exitBCol").asInt());
            boolean humanOnMove = root.get("humanOnMove").asBoolean();

            List<Vehicle> vehicles = new ArrayList<>();
            for (JsonNode vNode : root.get("vehicles")) {
                String type = vNode.get("type").asText();
                char id = vNode.get("id").asText().charAt(0);
                int r = vNode.get("row").asInt();
                int c = vNode.get("col").asInt();
                int len = vNode.get("length").asInt();
                Orientation orientation = Orientation.valueOf(vNode.get("orientation").asText());
                if ("HERO".equalsIgnoreCase(type)) {
                    vehicles.add(new HeroCar(id, new Position(r, c), len, orientation));
                } else {
                    vehicles.add(new ObstacleVehicle(id, new Position(r, c), len, orientation));
                }
            }
            return new SavedGame(new Board(rows, cols, exitA, exitB, vehicles, humanOnMove), playerName);
        } catch (Exception e) {
            LOGGER.error("Hibas JSON fajl: {} ({})", path, e.getMessage());
            return null;
        }
    }
}