# Sword and Staff — Minecraft Combat Mod (Fabric 1.21.1 / Java 21)

Dự án mã nguồn hoàn chỉnh cho **Sword and Staff**, mod chiến đấu phong cách RPG / Anime Action dành cho **Minecraft 1.21.1 (Fabric)**.

## 1. Hệ thống vũ khí (6 vũ khí riêng biệt)
- **Sword (Kiếm — Combo M1 5 đòn)**:
  - **Hỏa Diệm Đao (`ember_katana`)**: Nguyên tố Hỏa, phong cách Iaido nhanh, màu cam-vàng.
  - **Băng Phong Kiếm (`glacier_blade`)**: Nguyên tố Băng, chém quét rộng & làm chậm, màu xanh băng-trắng.
  - **Hư Không Cự Kiếm (`void_greatsword`)**: Nguyên tố Hư Không, đòn nặng hút mục tiêu, màu tím-đen.
- **Staff (Trượng phép — Combo M1 4 đòn)**:
  - **Thái Dương Trượng (`solar_staff`)**: Nguyên tố Quang/Hỏa, tia sáng & bùng nổ, màu vàng-trắng.
  - **Lôi Đình Trượng (`tempest_staff`)**: Nguyên tố Lôi, sét đánh tầm xa, màu xanh điện.
  - **Thực Nguyệt Trượng (`eclipse_staff`)**: Nguyên tố Hư Không, cầu bóng tối & kéo trọng lực, màu tím-hồng đậm.

## 2. Điều khiển & Kỹ năng (30 kỹ năng riêng — 5 kỹ năng/vũ khí)
- **Chuột trái (`M1`)**: Đánh thường theo chuỗi combo (Sword 5 hit, Staff 4 hit), hit cuối có VFX mạnh & knockback lớn hơn.
- **`Z` — Skill 1**: Đòn tấn công nhanh / tia phép.
- **`X` — Skill 2**: Đòn diện rộng (AoE).
- **`C` — Skill 3**: Kỹ năng đặc biệt (giáp Absorption / kéo / làm chậm).
- **`V` — Skill 4**: Di chuyển / lao tới (Dash).
- **`R` — Ultimate**: Chiêu cuối điện ảnh (cột năng lượng + sóng xung kích + sát thương diện rộng).

Có thể đổi phím trong **Options → Controls → Key Binds → Sword and Staff Combat**.

## 3. Hệ thống Animation thủ tục (Keyframe)
Toàn bộ animation được nội suy mượt (cubic ease-in-out) kèm hệ thống **priority** chống xung đột:
- `idle_sword`, `idle_staff`, `walk_combat`, `run_sword`, `run_staff`, `jump_combat`
- `sword_m1_1` .. `sword_m1_5`, `staff_m1_1` .. `staff_m1_4`
- `skill_cast_sword`, `skill_cast_staff`, `skill_quick_thrust`, `skill_aoe_spin`, `skill_special_channel`, `skill_dash`
- `ultimate_sword_cinematic`, `ultimate_staff_cinematic`
- `hit_reaction`, `victory_pose`

## 4. HUD, VFX & Tối ưu Multiplayer
- **Server-authoritative**: Toàn bộ sát thương, crit, knockback, combo counter, cooldown đều xử lý ở server và đồng bộ qua gói tin `CustomPayload`.
- **HUD hiện đại**: Thanh máu người chơi có hiệu ứng tụt chậm (damage trail), thanh máu mục tiêu phía trên, thanh 5 kỹ năng kèm thời gian hồi chiêu, bảng đếm Combo (`C` → `SSS`), số sát thương pop-up & viền sáng khi Crit.
- **VFX có giới hạn hạt**: Cấu hình `maxParticlesPerTick` trong `config/swordandstaff.json` giúp tránh lag khi đánh đông.

## 5. Cách biên dịch thành file `.jar`
Yêu cầu: **JDK 21** và kết nối mạng để tải Fabric/Minecraft dependencies lần đầu.
```bash
# 1. Giải nén thư mục dự án
# 2. Mở terminal tại thư mục gốc (chứa build.gradle)
gradle wrapper --gradle-version 8.10
./gradlew build
```
File `.jar` hoàn chỉnh sẽ nằm ở `build/libs/swordandstaff-1.0.0.jar`. Chép vào thư mục `mods/` cùng với **Fabric API** cho Minecraft **1.21.1**.

## 6. Cấu hình (`config/swordandstaff.json`)
Tự động tạo khi chạy mod lần đầu, cho phép tùy chỉnh:
- `pvpDamageMultiplier` (mặc định `0.72`)
- `pveDamageMultiplier` (mặc định `1.00`)
- `globalCooldownMultiplier` (mặc định `1.00`)
- `critChance` (`0.18`), `critMultiplier` (`1.65`)
- `comboResetTicks` (`75`), `maxParticlesPerTick` (`220`)
- `enableCombatHud`, `enableFloatingDamage`
