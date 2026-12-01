package com.aispringmanager.audit;

import java.util.List;

public record PageResponse<T>(List<T> rows, long total) {
}
