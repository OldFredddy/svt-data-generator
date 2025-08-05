// src/main/java/com/chsbk/boilers_web/services/BoilersDataService.java
package com.chsbk.boilers_web.services;

import com.chsbk.boilers_web.entities.Boiler;
import com.google.gson.Gson;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
@Slf4j
public class BoilersDataService {

    private final OkHttpClient http = new OkHttpClient();
    private final Gson gson = new Gson();

    private static final int BOILERS_COUNT = 14;

    // Версии и последнее изменённое значение по котлам, чтобы правдоподобно менять lastValueChangedTime
    private final long[] versions = new long[BOILERS_COUNT];
    private final String[] lastTPod = new String[BOILERS_COUNT];
    private final String[] lastPPod = new String[BOILERS_COUNT];
    private final String[] lastTUlica = new String[BOILERS_COUNT];
    private final String[] lastTPlan = new String[BOILERS_COUNT];

    @Value("${boilers.setParamsUrl:http://localhost:8080/setBoilersParams}")
    private String setParamsUrl;

    public BoilersDataService() {
        // Инициализируем версии случайными стартовыми значениями (как в примере — большие числа)
        long seed = 10_000;
        for (int i = 0; i < BOILERS_COUNT; i++) {
            versions[i] = seed + ThreadLocalRandom.current().nextInt(1000, 30_000);
        }
    }

    /**
     * Генерация и отправка снапшота раз в N миллисекунд.
     * Настраивается через boilers.testgen.period-ms (по умолчанию 3000).
     */
    @Scheduled(initialDelay = 0, fixedDelayString = "${boilers.testgen.period-ms:3000}")
    public void pushTestSnapshot() {
        try {
            List<Boiler> snapshot = generateSnapshot();
            String json = gson.toJson(snapshot);

            RequestBody body = RequestBody.create(
                    json, MediaType.get("application/json; charset=utf-8"));

            Request request = new Request.Builder()
                    .url(setParamsUrl)
                    .post(body)
                    .build();

            http.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, java.io.IOException e) {
                    log.error("Не удалось отправить тестовые параметры котлов: {}", e.getMessage());
                }

                @Override
                public void onResponse(Call call, Response response) {
                    if (response.isSuccessful()) {
                        log.info("Тестовые параметры котлов отправлены ({} котлов).", snapshot.size());
                    } else {
                        log.warn("Ответ {} при отправке тестовых параметров: {}", response.code(), response.message());
                    }
                    response.close();
                }
            });

        } catch (Exception e) {
            log.error("Ошибка при генерации/отправке тестовых данных: ", e);
        }
    }

    /** Генерация данных в диапазонах, близких к предоставленному примеру. */
    private List<Boiler> generateSnapshot() {
        long now = Instant.now().toEpochMilli();
        List<Boiler> list = new ArrayList<>(BOILERS_COUNT);

        for (int id = 0; id < BOILERS_COUNT; id++) {
            Boiler b = new Boiler();

            // isOk: 1 (норма) или 2 (ошибка), с перевесом в сторону 2 как в примере
            int isOk = chance(70) ? 2 : 1; // ~70% "2"
            b.setIsOk(isOk);

            // Базовые диапазоны, приближенные к вашему JSON
            // tUlica: ~14..24 (иногда 16..18), 2 знака после запятой макс.
            String tUlica = str(dec(random(14.0, 24.0), 2));

            // tPod: 0..50 (с кейсами 0 для "отключенного" состояния)
            String tPod = (chance(15) ? "0" : str(dec(random(13.0, 50.0), 2)));

            // pPod: обычно 0..0.5; для id=5 — аномально ~90..100 как в примере
            String pPod = (id == 5)
                    ? str(dec(random(90.0, 100.0), 1))   // 94.5 в примере — попадём в этот коридор
                    : (chance(20) ? "0" : str(dec(random(0.05, 0.5), 2)));

            // tPlan: либо 0, либо около tPod/круглое 40..55
            String tPlan = chance(10) ? "0"
                    : (chance(60) ? tPod
                    : str(dec(random(40.0, 55.0), 0)));

            // tAlarm: ~35..53
            String tAlarm = str(dec(random(34.5, 53.5), 5));

            // imageResId = id (как в примере)
            int imageResId = id;

            // pPodLowFixed / pPodHighFixed — фиксируем узкий набор значений, как в примере
            String pPodLowFixed = pickLowFixed(id);
            String pPodHighFixed = pickHighFixed(id);

            // tPodFixed — в примере всегда "-1"
            String tPodFixed = "-1";

            // Версия монотонно растёт
            long newVersion = ++versions[id];

            // lastUpdated: текущее время
            long lastUpdated = now;

            // lastValueChangedTime — меняем, только если что-то реально поменялось
            boolean changed = changed(id, tPod, pPod, tUlica, tPlan);
            long lastValueChangedTime = changed ? now : prevLastValueChangedTimeOr(now);

            // Собираем
            b.setTPod(tPod);
            b.setPPod(pPod);
            b.setTUlica(tUlica);
            b.setTPlan(tPlan);
            b.setTAlarm(tAlarm);
            b.setImageResId(imageResId);
            b.setPPodLowFixed(pPodLowFixed);
            b.setPPodHighFixed(pPodHighFixed);
            b.setTPodFixed(tPodFixed);
            b.setId(id);
            b.setVersion(newVersion);
            b.setLastUpdated(lastUpdated);
            b.setLastValueChangedTime(lastValueChangedTime);

            // Обновим "предыдущие" значения для следующего снапшота
            lastTPod[id] = tPod;
            lastPPod[id] = pPod;
            lastTUlica[id] = tUlica;
            lastTPlan[id] = tPlan;

            list.add(b);
        }

        return list;
    }

    // --- Вспомогательные методы ---

    private boolean changed(int id, String tPod, String pPod, String tUlica, String tPlan) {
        return diff(lastTPod[id], tPod) ||
                diff(lastPPod[id], pPod) ||
                diff(lastTUlica[id], tUlica) ||
                diff(lastTPlan[id], tPlan);
    }

    private boolean diff(String a, String b) {
        if (a == null) return true;
        // считаем значимым изменением отличие > 0.01
        try {
            double da = Double.parseDouble(a);
            double db = Double.parseDouble(b);
            return Math.abs(da - db) > 0.01;
        } catch (NumberFormatException e) {
            return !a.equals(b);
        }
    }

    // если раньше не менялось — вернём now - 10..30 секунд, чтобы выглядело правдоподобно
    private long prevLastValueChangedTimeOr(long now) {
        return now - ThreadLocalRandom.current().nextLong(10_000, 30_000);
    }

    private static double random(double min, double max) {
        return ThreadLocalRandom.current().nextDouble(min, max);
    }

    private static boolean chance(int percent) {
        return ThreadLocalRandom.current().nextInt(100) < percent;
    }

    private static double dec(double v, int scale) {
        return new BigDecimal(v).setScale(scale, RoundingMode.HALF_UP).doubleValue();
    }

    private static String str(double v) {
        // убираем лишние нули в конце
        String s = BigDecimal.valueOf(v).stripTrailingZeros().toPlainString();
        return s.contains(".") ? s : s;
    }

    private static String pickLowFixed(int id) {
        // Значения подобраны из вашего примера и их окрестности
        String[] pool = {
                "0.3","0.3","0.2","0.3","0.12","0.3","0.05",
                "0.32","0.3","0.32","0.32","0.32","0.05","0.22"
        };
        return pool[Math.min(id, pool.length - 1)];
    }

    private static String pickHighFixed(int id) {
        String[] pool = {
                "0.5","0.5","0.43","0.5","0.35","0.35","0.5",
                "0.5","0.5","0.5","0.5","0.5","0.5","0.53"
        };
        return pool[Math.min(id, pool.length - 1)];
    }
}
