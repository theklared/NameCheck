package net.mll.namecheck.service;

import org.jetbrains.annotations.Nullable;

public record APIResult(
	@Nullable String uuid,
	@Nullable String name,
	@Nullable String timestamp
) { }
