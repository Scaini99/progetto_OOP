public class GarageRepository {
    // ---- Memoria e permanenza ----
    private static Map<String, Car> garageMemoria = new LinkedHashMap<>();
      // JSON compatibile con la versione C#: chiavi in PascalCase ed enum salvati come numeri
    private static final Gson GSON = new GsonBuilder()
            .setFieldNamingPolicy(FieldNamingPolicy.UPPER_CAMEL_CASE)
            .registerTypeAdapterFactory(new NumericEnumFactory())
            .create();

    private static final class NumericEnumFactory implements TypeAdapterFactory {
        @Override
        @SuppressWarnings("unchecked")
        public <T> TypeAdapter<T> create(Gson gson, TypeToken<T> type) {
            if (!type.getRawType().isEnum()) return null;
            T[] values = (T[]) type.getRawType().getEnumConstants();
            return new TypeAdapter<T>() {
                @Override
                public void write(JsonWriter out, T value) throws IOException {
                    out.value(((Enum<?>) value).ordinal());
                }

                @Override
                public T read(JsonReader in) throws IOException {
                    return values[in.nextInt()];
                }
            }.nullSafe();
        }
    }

    public static void saveCarList(String file) throws IOException {
        if (file == null || file.isBlank()) throw new IllegalArgumentException("Il nome del file non può essere vuoto.");
        Files.writeString(Path.of(file), GSON.toJson(garageMemoria));
    }

    public static void reuseOldList(String file) throws IOException {
        if (file == null || file.isBlank()) throw new IllegalArgumentException("Il nome del file non può essere vuoto.");
        Path path = Path.of(file);
        if (!Files.exists(path)) throw new FileNotFoundException("Il file '" + file + "' non esiste.");

        Type type = new TypeToken<LinkedHashMap<String, Car>>() { }.getType();
        Map<String, Car> loaded = GSON.fromJson(Files.readString(path), type);
        garageMemoria = loaded != null ? loaded : new LinkedHashMap<>();
    }
}
