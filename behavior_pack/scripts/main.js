import { world } from "@minecraft/server";
import { ActionFormData, ModalFormData } from "@minecraft/server-ui";

const waypoints = new Map();

function getWaypoints(playerId) {
  if (!waypoints.has(playerId)) waypoints.set(playerId, []);
  return waypoints.get(playerId);
}

function positionText(player) {
  const p = player.location;
  return `X: ${Math.floor(p.x)}  Y: ${Math.floor(p.y)}  Z: ${Math.floor(p.z)}\nDimension: ${player.dimension.id}`;
}

async function openLauncher(player) {
  const form = new ModalFormData()
    .title("§5ELVION CLIENT")
    .dropdown("Choose an app", [
      "Waypoint Book",
      "Coordinate Finder",
      "Quick Status"
    ], 0)
    .toggle("Mobile-friendly layout", true);

  let response;
  try {
    response = await form.show(player);
  } catch {
    player.sendMessage("§cElvion could not open. Try again in a moment.");
    return;
  }
  if (response.canceled) return;

  const selected = response.formValues?.[0] ?? 0;
  if (selected === 0) return openWaypointBook(player);
  if (selected === 1) return openCoordinates(player);
  return openQuickStatus(player);
}

async function openCoordinates(player) {
  const form = new ActionFormData()
    .title("§5COORDINATE FINDER")
    .body(positionText(player))
    .button("Refresh coordinates")
    .button("Back to Elvion launcher");

  let response;
  try {
    response = await form.show(player);
  } catch {
    return;
  }
  if (response.canceled) return;
  if (response.selection === 0) return openCoordinates(player);
  return openLauncher(player);
}

async function openQuickStatus(player) {
  const form = new ActionFormData()
    .title("§5QUICK STATUS")
    .body(
      `Player: ${player.name}\n${positionText(player)}\n\nElvion Client v1.0.0\nMode: Bedrock Script API`
    )
    .button("Back to Elvion launcher");

  try {
    const response = await form.show(player);
    if (!response.canceled) return openLauncher(player);
  } catch {
    // The player may have closed the form or left the world.
  }
}

async function openWaypointBook(player) {
  const saved = getWaypoints(player.id);
  const form = new ActionFormData()
    .title("§5WAYPOINT BOOK")
    .body(saved.length
      ? "Saved waypoints:\n" + saved.map((w, i) => `${i + 1}. ${w.name} — ${w.coords}`).join("\n")
      : "No waypoints saved yet.")
    .button("Save my current location")
    .button("Back to Elvion launcher");

  let response;
  try {
    response = await form.show(player);
  } catch {
    return;
  }
  if (response.canceled) return;
  if (response.selection === 1) return openLauncher(player);
  if (response.selection !== 0) return;

  const nameForm = new ModalFormData()
    .title("§5SAVE WAYPOINT")
    .textField("Waypoint name", "e.g. Home", "My Waypoint");

  let nameResponse;
  try {
    nameResponse = await nameForm.show(player);
  } catch {
    return;
  }
  if (nameResponse.canceled) return openWaypointBook(player);

  const name = String(nameResponse.formValues?.[0] ?? "My Waypoint").trim().slice(0, 32) || "My Waypoint";
  const p = player.location;
  saved.push({
    name,
    coords: `${Math.floor(p.x)}, ${Math.floor(p.y)}, ${Math.floor(p.z)}`,
    dimension: player.dimension.id
  });
  player.sendMessage(`§aElvion: waypoint "${name}" saved!`);
  return openWaypointBook(player);
}

world.afterEvents.itemUse.subscribe((event) => {
  if (event.itemStack.typeId !== "minecraft:compass") return;
  openLauncher(event.source);
});

world.afterEvents.playerSpawn.subscribe((event) => {
  if (!event.initialSpawn) return;
  event.player.sendMessage("§5Elvion Client §7loaded. Use a §fCompass §7to open the launcher.");
});

world.afterEvents.playerLeave.subscribe((event) => {
  waypoints.delete(event.playerId);
});
