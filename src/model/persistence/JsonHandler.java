package model.persistence;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * TEMPLATE METHOD pattern: the abstract base of all three JSON handlers.
 *
 * Every JSON file in this project has the same shape: one array of objects.
 *     [ { ...item 1... }, { ...item 2... } ]
 *
 * Loading and saving such a file is always the same steps; only
 * "turn ONE object into a Java object" (and back) is different per file.
 * So:
 *   - loadAll() and saveAll() are the TEMPLATE METHODS. They hold the fixed
 *     steps and are final, so a subclass cannot change the algorithm.
 *   - parseItem() and serializeItem() are the abstract STEPS that each
 *     subclass fills in (Account / Event / Registration).
 *   - postLoad() is an optional HOOK: it does nothing here, and a subclass
 *     may override it to do extra work after loading
 *
 * <T> the generic type parameter stored in the file (Person, Event or Registration)
 */
public abstract class JsonHandler<T> {

    // protected so subclasses can read the path of the JSON file like data/Accounts.json
    protected String filePath;

    public JsonHandler(String filePath) {
        this.filePath = filePath;
    }

    /**
     * TEMPLATE METHOD: reads the whole file and returns its items.
     *  1. make sure the file exists
     *  2. read the text and parse it as a JSON array
     *  3. call parseItem() on each object in the array
     *  4. call the postLoad() hook
     */
    public final List<T> loadAll() {
        List<T> items = new ArrayList<>();
        try {
            ensureFileExists();

            // Read the whole file into one String
            // Files.readString reads the file as text
            String text = Files.readString(Path.of(filePath));

            // An empty file is treated like an empty list []
            if (text.trim().isEmpty()) {
                text = "[]";
            }

            JSONArray array = new JSONArray(text);
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                items.add(parseItem(obj));   // step done by the subclass
            }
        } catch (IOException | JSONException e) {
            // We stop instead of returning an empty list: an empty list would be
            // saved later and wipe out the real data in the broken file
            throw new IllegalStateException("Could not read " + filePath + ": " + e.getMessage(), e);
        }

        postLoad(items);                     // hook, may be overridden
        return items;
    }

    /**
     * TEMPLATE METHOD: writes all items to the file, replacing what was there.
     *  1. make sure the file exists
     *  2. call serializeItem() on each item and put the result in a JSON array
     *  3. write the array to the file (indented so it is easy to read)
     */
    public final void saveAll(List<T> items) {
        try {
            ensureFileExists();

            JSONArray array = new JSONArray();
            for (T item : items) {
                array.put(serializeItem(item));  // step done by the subclass
            }

            // toString(4) = print with 4 spaces of indentation
            // Files.writeString writes the text as UTF-8 and replaces the old content (Java 11+)
            Files.writeString(Path.of(filePath), array.toString(4));
        } catch (IOException e) {
            throw new IllegalStateException("Could not save " + filePath + ": " + e.getMessage(), e);
        }
    }

    /** Creates the folder and an empty [] file if the file does not exist yet */
    //verifies..initializes the target file
    private void ensureFileExists() throws IOException {
        File file = new File(filePath);
        if (file.exists()) {
            return;
        }
        File folder = file.getParentFile();
        if (folder != null && !folder.exists()) {
            folder.mkdirs();
        }
        Files.writeString(file.toPath(), "[]");
    }

    public String getFilePath() {
        return filePath;
    }

    //Hollywood Principle: Don't call us, we'll call you.
    /** STEP: turn one JSON object from the file into a Java object */
    protected abstract T parseItem(JSONObject jsonObj);

    /** STEP: turn one Java object into a JSON object for the file */
    protected abstract JSONObject serializeItem(T item);

    /**
     * HOOK: runs after all items are loaded. Does nothing by default.
     * Subclasses override it when they need extra work (example: fixing id counters)
     */
    protected void postLoad(List<T> items) {
        // hook empty on purpose
    }
}
