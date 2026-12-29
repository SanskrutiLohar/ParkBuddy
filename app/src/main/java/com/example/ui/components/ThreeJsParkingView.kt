package com.example.ui.components

import android.annotation.SuppressLint
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.LocalParking
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedFilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.model.ParkingLot
import com.example.model.ParkingSlot
import com.example.model.SpotType
import com.example.ui.theme.ParkEmeraldSuccess
import com.example.ui.theme.ParkPurpleEV
import com.example.ui.theme.ParkRoseOccupied

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun ThreeJsParkingView(
    lot: ParkingLot,
    onClose: () -> Unit,
    onBookSlot: (ParkingSlot) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSlotCode by remember { mutableStateOf("A-03") }
    var selectedSlotType by remember { mutableStateOf(SpotType.EV_CHARGING) }
    var isSelectedSlotAvailable by remember { mutableStateOf(true) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    val threeJsHtml = remember(lot.id) {
        generateThreeJsParkingHtml(lot)
    }

    Box(modifier = modifier.fillMaxSize().testTag("threejs_3d_container")) {
        // Full-bleed WebGL Canvas via WebView
        AndroidView(
            factory = { context ->
                WebView(context).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.loadWithOverviewMode = true
                    settings.useWideViewPort = true
                    webViewClient = WebViewClient()

                    addJavascriptInterface(
                        object {
                            @JavascriptInterface
                            fun onSlotSelected(code: String, type: String, available: Boolean) {
                                post {
                                    selectedSlotCode = code
                                    isSelectedSlotAvailable = available
                                    selectedSlotType = when (type) {
                                        "EV" -> SpotType.EV_CHARGING
                                        "ACCESSIBLE" -> SpotType.ACCESSIBLE
                                        else -> SpotType.STANDARD
                                    }
                                }
                            }
                        },
                        "AndroidBridge"
                    )

                    loadDataWithBaseURL("https://parkbuddy.app", threeJsHtml, "text/html", "UTF-8", null)
                    webViewRef = this
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // Top Floating HUD Header (<= 15% viewport footprint)
        Surface(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(18.dp),
            color = Color(0xDD0A1128),
            shadowElevation = 8.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ViewInAr,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "3D Virtual Lot",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = ParkEmeraldSuccess.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = "Three.js PBR",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ParkEmeraldSuccess,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = lot.name,
                            fontSize = 11.sp,
                            color = Color(0xFFA0AEC0)
                        )
                    }
                }

                IconButton(
                    onClick = onClose,
                    modifier = Modifier.size(36.dp).testTag("close_3d_view_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close 3D View",
                        tint = Color.White
                    )
                }
            }
        }

        // Camera Presets Floating Dock (Middle-Right)
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xDD0A1128)
            ) {
                Column(
                    modifier = Modifier.padding(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ElevatedFilterChip(
                        selected = true,
                        onClick = { webViewRef?.evaluateJavascript("window.setCameraView('perspective');", null) },
                        label = { Text("45° Aerial", fontSize = 11.sp) },
                        colors = FilterChipDefaults.elevatedFilterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = Color.White
                        )
                    )
                    ElevatedFilterChip(
                        selected = false,
                        onClick = { webViewRef?.evaluateJavascript("window.setCameraView('topdown');", null) },
                        label = { Text("Drone Top", fontSize = 11.sp) }
                    )
                    ElevatedFilterChip(
                        selected = false,
                        onClick = { webViewRef?.evaluateJavascript("window.setCameraView('gate');", null) },
                        label = { Text("Gate Entry", fontSize = 11.sp) }
                    )
                }
            }
        }

        // Bottom Viewport Control Dock (<= 15% Viewport Footprint)
        Card(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(16.dp)
                .testTag("3d_slot_control_dock"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xEE0A1128)),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                when (selectedSlotType) {
                                    SpotType.EV_CHARGING -> ParkPurpleEV
                                    SpotType.ACCESSIBLE -> MaterialTheme.colorScheme.tertiary
                                    else -> MaterialTheme.colorScheme.primary
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = selectedSlotCode,
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp
                        )
                    }

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Slot $selectedSlotCode",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isSelectedSlotAvailable) "• Available" else "• Occupied",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isSelectedSlotAvailable) ParkEmeraldSuccess else ParkRoseOccupied
                            )
                        }
                        Text(
                            text = "${selectedSlotType.label} • $${String.format("%.2f", lot.hourlyRate)}/hr",
                            fontSize = 12.sp,
                            color = Color(0xFF94A3B8)
                        )
                    }
                }

                Button(
                    onClick = {
                        val matched = lot.slots.firstOrNull { it.slotCode == selectedSlotCode }
                            ?: ParkingSlot(
                                id = "${lot.id}_slot_$selectedSlotCode",
                                slotCode = selectedSlotCode,
                                floorLevel = "Floor 1 (Ground)",
                                type = selectedSlotType,
                                isAvailable = isSelectedSlotAvailable
                            )
                        onBookSlot(matched)
                    },
                    enabled = isSelectedSlotAvailable,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier.testTag("book_3d_slot_button")
                ) {
                    Text(
                        text = if (isSelectedSlotAvailable) "Book Slot" else "Occupied",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

private fun generateThreeJsParkingHtml(lot: ParkingLot): String {
    return """
    <!DOCTYPE html>
    <html lang="en">
    <head>
      <meta charset="UTF-8">
      <meta name="viewport" content="width=device-width, initial-scale=1.0, user-scalable=no">
      <title>ParkBuddy 3D</title>
      <style>
        body, html {
          margin: 0;
          padding: 0;
          width: 100%;
          height: 100%;
          overflow: hidden;
          background: #0A1128;
          font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif;
          touch-action: none;
        }
        #webgl-canvas {
          width: 100%;
          height: 100%;
          display: block;
        }
      </style>
      <script src="https://cdnjs.cloudflare.com/ajax/libs/three.js/r128/three.min.js"></script>
      <script src="https://cdn.jsdelivr.net/npm/three@0.128.0/examples/js/controls/OrbitControls.js"></script>
    </head>
    <body>
      <canvas id="webgl-canvas"></canvas>

      <script>
        // Setup Three.js Scene, Camera, and Studio PBR Renderer
        const canvas = document.getElementById('webgl-canvas');
        const scene = new THREE.Scene();
        scene.background = new THREE.Color(0x0A1128);
        scene.fog = new THREE.FogExp2(0x0A1128, 0.015);

        const camera = new THREE.PerspectiveCamera(45, window.innerWidth / window.innerHeight, 0.1, 1000);
        camera.position.set(0, 22, 28);

        const renderer = new THREE.WebGLRenderer({ canvas: canvas, antialias: true, alpha: false, powerPreference: "high-performance" });
        renderer.setSize(window.innerWidth, window.innerHeight);
        renderer.setPixelRatio(Math.min(window.devicePixelRatio, 2));
        renderer.toneMapping = THREE.ACESFilmicToneMapping;
        renderer.toneMappingExposure = 1.15;
        renderer.shadowMap.enabled = true;
        renderer.shadowMap.type = THREE.PCFSoftShadowMap;

        // Damped OrbitControls
        const controls = new THREE.OrbitControls(camera, renderer.domElement);
        controls.enableDamping = true;
        controls.dampingFactor = 0.05;
        controls.maxPolarAngle = Math.PI / 2.15;
        controls.minDistance = 8;
        controls.maxDistance = 55;
        controls.target.set(0, 0, 0);

        // Studio PBR Lighting: Warm key sun + cool hemisphere fill
        const hemiLight = new THREE.HemisphereLight(0x4A6B82, 0x0A1128, 0.8);
        scene.add(hemiLight);

        const sunLight = new THREE.DirectionalLight(0xFFF4E6, 1.4);
        sunLight.position.set(20, 35, 18);
        sunLight.castShadow = true;
        sunLight.shadow.mapSize.width = 1024;
        sunLight.shadow.mapSize.height = 1024;
        sunLight.shadow.camera.near = 0.5;
        sunLight.shadow.camera.far = 80;
        sunLight.shadow.camera.left = -25;
        sunLight.shadow.camera.right = 25;
        sunLight.shadow.camera.top = 25;
        sunLight.shadow.camera.bottom = -25;
        sunLight.shadow.bias = -0.0005;
        scene.add(sunLight);

        // Ground: Procedural Asphalt Parking Deck
        const groundGeo = new THREE.PlaneGeometry(60, 48);
        const groundMat = new THREE.MeshStandardMaterial({
          color: 0x1E2430,
          roughness: 0.85,
          metalness: 0.1
        });
        const ground = new THREE.Mesh(groundGeo, groundMat);
        ground.rotation.x = -Math.PI / 2;
        ground.receiveShadow = true;
        scene.add(ground);

        // Interactive Parking Bays Group & Raycasting Array
        const raycastBays = [];
        let selectedBayMesh = null;

        // Procedural 3-12 Part Vehicle Creator
        function createCompositeVehicle(colorHex, isEv) {
          const car = new THREE.Group();

          // 1. Soft radial contact shadow
          const shadowGeo = new THREE.PlaneGeometry(3.6, 2.0);
          const shadowMat = new THREE.MeshBasicMaterial({ color: 0x000000, transparent: true, opacity: 0.45 });
          const shadow = new THREE.Mesh(shadowGeo, shadowMat);
          shadow.rotation.x = -Math.PI / 2;
          shadow.position.y = 0.02;
          car.add(shadow);

          // 2. Main chassis body
          const bodyGeo = new THREE.BoxGeometry(3.2, 0.65, 1.6);
          const bodyMat = new THREE.MeshStandardMaterial({ color: colorHex, roughness: 0.25, metalness: 0.7 });
          const body = new THREE.Mesh(bodyGeo, bodyMat);
          body.position.y = 0.5;
          body.castShadow = true;
          car.add(body);

          // 3. Cabin Greenhouse Glass
          const cabinGeo = new THREE.BoxGeometry(1.8, 0.55, 1.35);
          const cabinMat = new THREE.MeshStandardMaterial({ color: 0x111827, roughness: 0.1, metalness: 0.9 });
          const cabin = new THREE.Mesh(cabinGeo, cabinMat);
          cabin.position.set(-0.2, 1.0, 0);
          cabin.castShadow = true;
          car.add(cabin);

          // 4-7. 4 Wheels (Tire + Rim)
          const tireGeo = new THREE.CylinderGeometry(0.32, 0.32, 0.22, 16);
          const tireMat = new THREE.MeshStandardMaterial({ color: 0x1A1A1A, roughness: 0.9, metalness: 0.1 });
          const rimGeo = new THREE.CylinderGeometry(0.18, 0.18, 0.24, 12);
          const rimMat = new THREE.MeshStandardMaterial({ color: 0xCCCCCC, roughness: 0.2, metalness: 0.8 });

          const wheelOffsets = [
            [-1.0, 0.32, 0.8],
            [1.0, 0.32, 0.8],
            [-1.0, 0.32, -0.8],
            [1.0, 0.32, -0.8]
          ];
          wheelOffsets.forEach(([wx, wy, wz]) => {
            const tire = new THREE.Mesh(tireGeo, tireMat);
            tire.rotation.x = Math.PI / 2;
            tire.position.set(wx, wy, wz);
            const rim = new THREE.Mesh(rimGeo, rimMat);
            tire.add(rim);
            car.add(tire);
          });

          // 8. Headlights (LED illuminated)
          const hlMat = new THREE.MeshBasicMaterial({ color: isEv ? 0x00E5FF : 0xFFFAED });
          const hlGeo = new THREE.BoxGeometry(0.08, 0.14, 0.32);
          const hlL = new THREE.Mesh(hlGeo, hlMat);
          hlL.position.set(1.6, 0.52, 0.5);
          const hlR = new THREE.Mesh(hlGeo, hlMat);
          hlR.position.set(1.6, 0.52, -0.5);
          car.add(hlL);
          car.add(hlR);

          // 9. Red Taillight Strip
          const tlMat = new THREE.MeshBasicMaterial({ color: 0xFF1744 });
          const tl = new THREE.Mesh(new THREE.BoxGeometry(0.06, 0.1, 1.3), tlMat);
          tl.position.set(-1.6, 0.55, 0);
          car.add(tl);

          return car;
        }

        // Procedural EV Charging Kiosk (3-12 parts)
        function createEvChargingKiosk() {
          const kiosk = new THREE.Group();
          // Base & Tower
          const tower = new THREE.Mesh(
            new THREE.BoxGeometry(0.5, 1.8, 0.5),
            new THREE.MeshStandardMaterial({ color: 0x2D3748, roughness: 0.3, metalness: 0.5 })
          );
          tower.position.y = 0.9;
          kiosk.add(tower);

          // Glowing Screen
          const screen = new THREE.Mesh(
            new THREE.PlaneGeometry(0.35, 0.5),
            new THREE.MeshBasicMaterial({ color: 0x00E5FF })
          );
          screen.position.set(0, 1.2, 0.26);
          kiosk.add(screen);

          // Top Beacon light
          const beacon = new THREE.Mesh(
            new THREE.SphereGeometry(0.12, 12, 12),
            new THREE.MeshBasicMaterial({ color: 0x8B5CF6 })
          );
          beacon.position.y = 1.9;
          kiosk.add(beacon);

          return kiosk;
        }

        // Build Parking Aisles with Rows of Stalls
        const rows = [
          { name: "A", z: -7, count: 6 },
          { name: "B", z: 7, count: 6 }
        ];

        const lineMat = new THREE.MeshBasicMaterial({ color: 0xE2E8F0 });

        rows.forEach((rowInfo) => {
          for (let i = 0; i < rowInfo.count; i++) {
            const stallX = -12.5 + (i * 5.0);
            const slotCode = rowInfo.name + "-0" + (i + 1);
            const isEv = (i === 2 || i === 3);
            const isOccupied = (i % 2 === 0);

            // Painted stall divider line
            const divider = new THREE.Mesh(new THREE.PlaneGeometry(0.12, 5.2), lineMat);
            divider.rotation.x = -Math.PI / 2;
            divider.position.set(stallX - 2.0, 0.03, rowInfo.z);
            scene.add(divider);

            // Interactive slot selection tile
            const slotTileGeo = new THREE.PlaneGeometry(3.8, 5.0);
            const slotTileMat = new THREE.MeshBasicMaterial({
              color: isEv ? 0x8B5CF6 : (isOccupied ? 0xEF4444 : 0x10B981),
              transparent: true,
              opacity: 0.18
            });
            const slotTile = new THREE.Mesh(slotTileGeo, slotTileMat);
            slotTile.rotation.x = -Math.PI / 2;
            slotTile.position.set(stallX, 0.04, rowInfo.z);
            slotTile.userData = {
              slotCode: slotCode,
              type: isEv ? "EV" : "STANDARD",
              isAvailable: !isOccupied
            };
            scene.add(slotTile);
            raycastBays.push(slotTile);

            // Status light orb floating above stall
            const orbMat = new THREE.MeshBasicMaterial({ color: isOccupied ? 0xEF4444 : (isEv ? 0x8B5CF6 : 0x10B981) });
            const statusOrb = new THREE.Mesh(new THREE.SphereGeometry(0.16, 12, 12), orbMat);
            statusOrb.position.set(stallX, 2.8, rowInfo.z + (rowInfo.z < 0 ? -2.2 : 2.2));
            scene.add(statusOrb);

            // If EV, place charging kiosk
            if (isEv) {
              const kiosk = createEvChargingKiosk();
              kiosk.position.set(stallX + 1.2, 0, rowInfo.z + (rowInfo.z < 0 ? -2.5 : 2.5));
              scene.add(kiosk);
            }

            // If occupied, place a composite procedural vehicle
            if (isOccupied) {
              const carColors = [0x1E40AF, 0xDC2626, 0x374151, 0x059669];
              const vehicle = createCompositeVehicle(carColors[i % carColors.length], isEv);
              vehicle.position.set(stallX, 0, rowInfo.z);
              if (rowInfo.z > 0) vehicle.rotation.y = Math.PI;
              scene.add(vehicle);
            }
          }
        });

        // Entrance Barrier Arm & Gate Kiosk
        const gate = new THREE.Group();
        const gatePost = new THREE.Mesh(new THREE.BoxGeometry(0.6, 1.4, 0.6), new THREE.MeshStandardMaterial({ color: 0xF59E0B }));
        gatePost.position.set(-18, 0.7, 0);
        gate.add(gatePost);
        const arm = new THREE.Mesh(new THREE.BoxGeometry(4.5, 0.15, 0.15), new THREE.MeshBasicMaterial({ color: 0xFFFFFF }));
        arm.position.set(-15.8, 1.1, 0);
        gate.add(arm);
        scene.add(gate);

        // Raycasting on Tap/Click to Select Bay
        const raycaster = new THREE.Raycaster();
        const mouse = new THREE.Vector2();

        function onPointerDown(event) {
          const rect = canvas.getBoundingClientRect();
          mouse.x = ((event.clientX - rect.left) / rect.width) * 2 - 1;
          mouse.y = -((event.clientY - rect.top) / rect.height) * 2 + 1;

          raycaster.setFromCamera(mouse, camera);
          const intersects = raycaster.intersectObjects(raycastBays);
          if (intersects.length > 0) {
            const hit = intersects[0].object;
            selectBay(hit);
          }
        }
        window.addEventListener('pointerdown', onPointerDown);

        function selectBay(bayMesh) {
          if (selectedBayMesh) {
            selectedBayMesh.material.opacity = 0.18;
          }
          selectedBayMesh = bayMesh;
          bayMesh.material.opacity = 0.65;

          const data = bayMesh.userData;
          if (window.AndroidBridge) {
            window.AndroidBridge.onSlotSelected(data.slotCode, data.type, data.isAvailable);
          }
        }

        // Camera Presets
        window.setCameraView = function(viewName) {
          if (viewName === 'topdown') {
            camera.position.set(0, 36, 0.1);
            controls.target.set(0, 0, 0);
          } else if (viewName === 'gate') {
            camera.position.set(-24, 6, 8);
            controls.target.set(-10, 1, 0);
          } else {
            camera.position.set(0, 22, 28);
            controls.target.set(0, 0, 0);
          }
        };

        // Resize handler
        window.addEventListener('resize', () => {
          camera.aspect = window.innerWidth / window.innerHeight;
          camera.updateProjectionMatrix();
          renderer.setSize(window.innerWidth, window.innerHeight);
        });

        // 60FPS Render Loop with Damping
        function animate() {
          requestAnimationFrame(animate);
          controls.update();
          renderer.render(scene, camera);
        }
        animate();
      </script>
    </body>
    </html>
    """.trimIndent()
}
