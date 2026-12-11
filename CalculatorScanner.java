import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Map;

public class CalculatorScanner {
    // Each table entry is either a destination state (MOVE) or a stop action.
    private static final int ERROR = -1, RECOGNIZE = -2;
    private static final int START = 0, ID = 1, INTEGER = 2, DOT = 3,
            DECIMAL = 4, COLON = 5, ASSIGN = 6, PLUS = 7, MINUS = 8,
            TIMES = 9, DIV = 10, LPAREN = 11, RPAREN = 12, SPACE = 13;

    private static final int LINE_COMMENT = 14, BLOCK = 15, BLOCK_STAR = 16, COMMENT = 17;
    // Zero means that no block comment is open between calls to scanLine.
    private static int blockLine, blockColumn;

    private static final String[] TOKEN = {
        null, "id", "number", null, "number", null, "assign", "plus",
        "minus", "times", "div", "lparen", "rparen", "white_space",
        "comment", null, null, "comment"
    };
    private static final Map<String, String> KEYWORDS =
            Map.of("read", "read", "write", "write");

    // Columns 0, 1, 2 are letter, digit and whitespace. Symbols start at 3.
    private static final String SYMBOLS = ".:=+-*/()";
    private static final int OTHER = 3 + SYMBOLS.length();
    private static final int[][] SCAN = buildTable();

    private static int column(char ch) {
        if ((ch >= 'a' && ch <= 'z') || (ch >= 'A' && ch <= 'Z')) return 0;
        if (ch >= '0' && ch <= '9') return 1;
        if (Character.isWhitespace(ch)) return 2;
        int index = SYMBOLS.indexOf(ch);
        return index < 0 ? OTHER : 3 + index;
    }

    private static int[][] buildTable() {
        int[][] table = new int[TOKEN.length][OTHER + 1];
        for (int state = 0; state < TOKEN.length; state++) {
            Arrays.fill(table[state], TOKEN[state] == null ? ERROR : RECOGNIZE);
        }
        table[START][0] = ID;
        table[ID][0] = ID;
        table[ID][1] = ID;
        table[START][1] = INTEGER;
        table[INTEGER][1] = INTEGER;
        table[START][column('.')] = DOT;
        table[INTEGER][column('.')] = DECIMAL;
        table[DOT][1] = DECIMAL;
        table[DECIMAL][1] = DECIMAL;
        table[START][column(':')] = COLON;
        table[COLON][column('=')] = ASSIGN;
        table[START][column('+')] = PLUS;
        table[START][column('-')] = MINUS;
        table[START][column('*')] = TIMES;
        table[START][column('/')] = DIV;
        table[START][column('(')] = LPAREN;
        table[START][column(')')] = RPAREN;
        table[START][2] = SPACE;
        table[SPACE][2] = SPACE;
        table[DIV][column('/')] = LINE_COMMENT;
        table[DIV][column('*')] = BLOCK;
        Arrays.fill(table[BLOCK], BLOCK);
        Arrays.fill(table[BLOCK_STAR], BLOCK);
        table[BLOCK][column('*')] = BLOCK_STAR;
        table[BLOCK_STAR][column('*')] = BLOCK_STAR;
        table[BLOCK_STAR][column('/')] = COMMENT;
        return table;
    }

    private static void scanLine(String line, int lineNumber) {
        int pos = 0;
        while (pos < line.length()) {
            int start = pos;
            int state = blockLine == 0 ? START : BLOCK;
            int lastState = START;
            int lastEnd = start;
            while (true) {
                if (state == LINE_COMMENT) return;
                if (pos == line.length() && blockLine != 0) return;
                // At end of line, OTHER closes the token without consuming input.
                int col = pos < line.length() ? column(line.charAt(pos)) : OTHER;
                int action = SCAN[state][col];
                if (action >= 0) {
                    if (TOKEN[state] != null) {
                        lastState = state;
                        lastEnd = pos;
                    }
                    if (state == DIV && action == BLOCK) {
                        blockLine = lineNumber;
                        blockColumn = start + 1;
                    } else if (action == COMMENT) {
                        blockLine = 0;
                    }
                    state = action;
                    pos++;
                    continue;
                }
                if (action == ERROR && lastState != START) {
                    state = lastState;
                    pos = lastEnd;
                } else if (action == ERROR) {
                    String message;
                    if (state == COLON) message = "expected '=' after ':'";
                    else if (state == DOT) message = "expected a digit after '.'";
                    else {
                        message = "unexpected character '" + line.charAt(pos) + "'";
                        pos++;
                    }
                    System.out.printf("Error at line %d, column %d: %s%n",
                            lineNumber, start + 1, message);
                    break;
                }
                // The lookahead is still at pos, ready for the next token.
                if (state != SPACE && state != COMMENT) {
                    String image = line.substring(start, pos);
                    String token = KEYWORDS.getOrDefault(image, TOKEN[state]);
                    System.out.printf("<%s, %s>%n", token, image);
                }
                break;
            }
        }
    }

    public static void main(String[] args) {
        if (args.length != 1) {
            System.err.println("Usage: java CalculatorScanner <input-file>");
            return;
        }
        try (BufferedReader reader = Files.newBufferedReader(Path.of(args[0]))) {
            blockLine = 0;
            String line;
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                scanLine(line, lineNumber++);
            }
            if (blockLine != 0) {
                System.out.printf("Error at line %d, column %d: unterminated block comment%n",
                        blockLine, blockColumn);
            }
        } catch (IOException ex) {
            System.err.println("Cannot read input file: " + ex.getMessage());
        }
    }
}
