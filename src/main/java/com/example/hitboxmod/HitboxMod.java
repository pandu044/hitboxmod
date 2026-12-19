ClientPreAttackCallback.EVENT.register((client, player, clickCount) -> {
    if (!HitboxConfig.enabled) return false;

    // Hanya proses saat benar-benar klik (bukan hold terus)
    if (clickCount == 0) return false;

    // Hormati attack cooldown (missTime)
    // field_1752 = missTime di mapping intermediary 1.21.x
    if (client.field_1752 > 0) return false;

    if (client.field_1687 == null || client.field_1761 == null) return false;

    class_239 cross = client.field_1765;

    // Kalau sudah mengunci entity secara vanilla, biarkan vanilla yang handle
    if (cross != null && cross.method_17783() == class_239.class_240.field_1331) {
        return false;
    }

    class_243 eye = player.method_33571();
    class_243 look = player.method_5828(1.0f);
    double reach = HitboxConfig.reach;
    class_243 end = eye.method_1019(look.method_1021(reach));

    double blockDist = Double.MAX_VALUE;
    if (cross != null && cross.method_17783() == class_239.class_240.field_1332) {
        blockDist = cross.method_17784().method_1022(eye);
    }

    class_1297 best = null;
    double bestDist = Double.MAX_VALUE;

    for (class_1297 e : client.field_1687.method_18112()) {
        if (!(e instanceof class_1309) || e == player || !e.method_5805() || e.method_7325()) continue;
        if (e == player.method_5854()) continue;

        // Pakai bounding box yang sudah di-expand oleh mixin
        Optional<class_243> hit = e.method_5829().method_992(eye, end);
        if (hit.isEmpty()) continue;

        double d = hit.get().method_1022(eye);
        if (d < bestDist && d <= reach) {
            bestDist = d;
            best = e;
        }
    }

    if (best == null || bestDist >= blockDist) return false;

    // Force attack
    client.field_1761.method_2918(player, best);
    player.method_6104(class_1268.field_5808);

    // Set cooldown biar tidak spam
    client.field_1752 = 10; // atau sesuaikan dengan attack speed

    return true; // batalkan vanilla karena sudah kita handle
});
