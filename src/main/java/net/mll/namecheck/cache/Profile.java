package net.mll.namecheck.cache;

import org.jspecify.annotations.Nullable;

import java.time.Instant;
import java.util.UUID;

public record Profile(UUID uuid, String name, @Nullable Instant changedAt) { }
