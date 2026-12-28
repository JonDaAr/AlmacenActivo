package app.almacen.api;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public record ErrorApi(Instant timestamp, int status, String error, String message,
                       Map<String, List<String>> fieldErrors) {}
