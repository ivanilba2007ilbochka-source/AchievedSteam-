const API_BASE = "";
const STEAM_LOGIN_PENDING_KEY = "achievement-tracker-steam-login-pending";
const STEAM_AUTHORIZED_KEY = "achievement-tracker-steam-authorized";

function setStatus(message, isError = false) {
    const status = document.getElementById("status");
    if (!status) return;
    status.textContent = message;
    status.classList.toggle("error", isError);
}

function requireSteamLogin() {
    if (sessionStorage.getItem(STEAM_AUTHORIZED_KEY) === "true") return true;
    setStatus("Sign in with Steam first.", true);
    return false;
}

function showRequestError(prefix, error) {
    if (error.status === 401) {
        sessionStorage.removeItem(STEAM_AUTHORIZED_KEY);
        document.querySelector(".steam-login-panel")?.classList.remove("hidden");
        document.getElementById("profile-card")?.classList.add("hidden");
        setStatus("Your Steam session has expired. Sign in with Steam again.", true);
        return;
    }
    setStatus(`${prefix}: ${error.message}`, true);
}

async function fetchJson(path) {
    const response = await fetch(`${API_BASE}${path}`);
    if (!response.ok) {
        throw await createResponseError(response);
    }
    return response.json();
}

async function createResponseError(response) {
    let detail = await response.text();
    try {
        const body = JSON.parse(detail);
        detail = body.detail || body.message || body.error || detail;
    } catch {
        // Keep the response body as-is when it is not JSON.
    }

    const error = new Error(detail || `The server responded with status ${response.status}`);
    error.status = response.status;
    return error;
}

function formatPlaytime(minutes) {
    const totalMinutes = Number(minutes);
    if (!Number.isFinite(totalMinutes) || totalMinutes < 0) return "No data";
    const hours = Math.floor(totalMinutes / 60);
    const remainingMinutes = totalMinutes % 60;
    if (hours === 0) return `${remainingMinutes} min`;
    return remainingMinutes === 0 ? `${hours} hr` : `${hours} hr ${remainingMinutes} min`;
}

function gameArtworkUrls(game, type) {
    if (!game.appId) return [];
    const appId = encodeURIComponent(game.appId);
    const artwork = type === "hero"
        ? ["library_hero.jpg", "header.jpg", "capsule_616x353.jpg"]
        : ["header.jpg", "capsule_616x353.jpg"];
    const urls = artwork.map(file => `https://cdn.akamai.steamstatic.com/steam/apps/${appId}/${file}`);

    if (game.iconImgUrl) {
        urls.push(`https://media.steampowered.com/steamcommunity/public/images/apps/${appId}/${encodeURIComponent(game.iconImgUrl)}.jpg`);
    }

    return urls;
}

function loadImageWithFallbacks(image, urls, onFailure) {
    let nextUrl = 0;
    image.onerror = () => {
        if (nextUrl < urls.length) {
            image.src = urls[nextUrl++];
        } else {
            image.onerror = null;
            onFailure();
        }
    };

    if (urls.length > 0) {
        image.src = urls[nextUrl++];
    } else {
        onFailure();
    }
}

function safeText(value, fallback = "—") {
    return value == null || String(value).trim() === "" ? fallback : String(value);
}

async function loadProfileLibraryPreview() {
    const grid = document.getElementById("profile-library-grid");
    if (!grid) return;

    try {
        const progressList = await fetchJson("/api/games");
        const visibleProgress = progressList.slice(0, 4);
        grid.replaceChildren(...visibleProgress.map(buildGameCard));
        grid.classList.toggle("empty", visibleProgress.length === 0);
        if (visibleProgress.length === 0) {
            grid.textContent = "Your library is empty";
        }
    } catch (error) {
        grid.textContent = "Could not load library preview";
    }
}

async function loadProfile() {
    const profilePath = "/api/profile";
    setStatus("Checking for a saved profile…");

    let profile;
    try {
        profile = await fetchJson(profilePath);
    } catch (error) {
        if (error.status !== 404) throw error;

        setStatus("No profile found. Loading data from Steam…");
        const response = await fetch(`${API_BASE}${profilePath}`, { method: "POST" });
        if (!response.ok && response.status !== 409) {
            throw await createResponseError(response);
        }

        setStatus("Retrieving saved profile…");
        profile = await fetchJson(profilePath);
    }

    const steamId = profile.steamId;
    sessionStorage.setItem(STEAM_AUTHORIZED_KEY, "true");
    document.querySelector(".steam-login-panel")?.classList.add("hidden");
    document.getElementById("profile-name").textContent = safeText(profile.name, "Steam Player");
    document.getElementById("profile-steam-id").textContent = `Steam ID: ${safeText(profile.steamId, steamId)}`;
    document.getElementById("profile-level").textContent = safeText(profile.level, "0");
    document.getElementById("total-games").textContent = safeText(profile.totalGames, "0");
    document.getElementById("started-games").textContent = safeText(profile.startedGames, "0");
    document.getElementById("total-playtime").textContent = profile.allPlaytimeMinutes == null
        ? "—"
        : formatPlaytime(profile.allPlaytimeMinutes);
    document.getElementById("top-game").textContent = safeText(profile.topPlayedGameName);
    document.getElementById("unlocked-achievements").textContent = safeText(profile.unlockedAchieves, "0");
    document.getElementById("platinum-count").textContent = safeText(profile.platinumCheck, "0");
    document.getElementById("gold-count").textContent = safeText(profile.goldCheck, "0");
    document.getElementById("platinum-count-copy").textContent = safeText(profile.platinumCheck, "0");
    document.getElementById("gold-count-copy").textContent = safeText(profile.goldCheck, "0");
    document.getElementById("silver-count").textContent = safeText(profile.silverCheck, "0");
    document.getElementById("bronze-count").textContent = safeText(profile.bronzeCheck, "0");
    document.getElementById("none-count").textContent = safeText(profile.none, "0");
    document.getElementById("open-library").href = "/library.html";
    document.getElementById("library-link").href = "/library.html";
    document.getElementById("achievements-link").href = "/achievements.html";

    const avatar = document.getElementById("profile-avatar");
    const placeholder = document.getElementById("avatar-placeholder");
    if (profile.avatarImgUrl) {
        avatar.src = profile.avatarImgUrl;
        avatar.alt = `Avatar of ${safeText(profile.name, "player")}`;
        avatar.hidden = false;
        placeholder.classList.add("hidden");
        avatar.onerror = () => {
            avatar.hidden = true;
            placeholder.classList.remove("hidden");
        };
    } else {
        avatar.hidden = true;
        placeholder.classList.remove("hidden");
    }

    document.getElementById("profile-card").classList.remove("hidden");
    await loadProfileLibraryPreview();
    setStatus("");
}

async function initProfile() {
    const refreshButton = document.getElementById("refresh-profile");
    const deleteAccountButton = document.getElementById("delete-account");
    const loginButton = document.getElementById("steam-login");

    loginButton.addEventListener("click", () => {
        sessionStorage.setItem(STEAM_LOGIN_PENDING_KEY, "true");
        sessionStorage.removeItem(STEAM_AUTHORIZED_KEY);
    });

    refreshButton.addEventListener("click", async () => {
        refreshButton.disabled = true;
        refreshButton.textContent = "Updating…";
        setStatus("Updating profile data…");

        try {
            const response = await fetch(`${API_BASE}/api/profile/refresh`, {
                method: "POST"
            });
            if (!response.ok) {
                throw await createResponseError(response);
            }

            await loadProfile();
            setStatus("Profile data updated.");
        } catch (error) {
            showRequestError("Failed to update profile", error);
        } finally {
            refreshButton.disabled = false;
            refreshButton.textContent = "Update";
        }
    });

    deleteAccountButton.addEventListener("click", async () => {
        if (!window.confirm("Delete your account and all saved progress? This action cannot be undone.")) return;

        deleteAccountButton.disabled = true;
        deleteAccountButton.textContent = "Deleting…";
        setStatus("Deleting account and saved data…");

        try {
            const response = await fetch(`${API_BASE}/auth/steam/delete`, { method: "DELETE" });
            if (!response.ok) {
                throw await createResponseError(response);
            }

            sessionStorage.removeItem(STEAM_AUTHORIZED_KEY);
            sessionStorage.removeItem(STEAM_LOGIN_PENDING_KEY);
            document.getElementById("profile-card").classList.add("hidden");
            document.querySelector(".steam-login-panel")?.classList.remove("hidden");
            setStatus("Account and saved progress deleted.");
        } catch (error) {
            showRequestError("Failed to delete account", error);
        } finally {
            deleteAccountButton.disabled = false;
            deleteAccountButton.textContent = "Delete account";
        }
    });

    const loginPending = sessionStorage.getItem(STEAM_LOGIN_PENDING_KEY) === "true";
    sessionStorage.removeItem(STEAM_LOGIN_PENDING_KEY);

    const authError = new URLSearchParams(window.location.search).get("error");
    if (authError === "steam") {
        setStatus("Failed to sign in with Steam. Please try again.", true);
        return;
    }

    try {
        const sessionResponse = await fetch(`${API_BASE}/auth/steam/session`);
        if (sessionResponse.status === 401) {
            sessionStorage.removeItem(STEAM_AUTHORIZED_KEY);
            if (loginPending) {
                setStatus("Failed to verify your Steam sign-in. Please try again.", true);
            }
            return;
        }
        if (!sessionResponse.ok) {
            throw await createResponseError(sessionResponse);
        }

        sessionStorage.setItem(STEAM_AUTHORIZED_KEY, "true");
        document.querySelector(".steam-login-panel")?.classList.add("hidden");
        await loadProfile();
    } catch (error) {
        showRequestError("Failed to load profile", error);
    }
}

function buildGameCard(progress) {
    const game = progress.game || {};
    const link = document.createElement("a");
    link.className = "game-card";
    link.href = `/game.html?appId=${encodeURIComponent(game.appId ?? "")}`;
    link.setAttribute("aria-label", `View progress: ${safeText(game.name, "Game")}`);

    const art = document.createElement("div");
    art.className = "game-card-art";
    const imageUrls = gameArtworkUrls(game, "card");
    if (imageUrls.length > 0) {
        const image = document.createElement("img");
        image.alt = "";
        image.loading = "lazy";
        loadImageWithFallbacks(image, imageUrls, () => {
            image.remove();
            art.textContent = "GAME";
        });
        art.append(image);
    } else {
        art.textContent = "GAME";
    }

    const body = document.createElement("div");
    body.className = "game-card-body";
    const title = document.createElement("h2");
    title.textContent = safeText(game.name, "Unknown game");
    const meta = document.createElement("div");
    meta.className = "game-card-meta";
    const time = document.createElement("span");
    time.textContent = formatPlaytime(progress.playtimeForever);
    const tier = document.createElement("strong");
    tier.textContent = safeText(progress.tier, "none");
    meta.append(time, tier);
    body.append(title, meta);
    link.append(art, body);
    return link;
}

function getTierRank(tier) {
    const ranks = { none: 0, bronze: 1, silver: 2, gold: 3, platinum: 4 };
    return ranks[String(tier ?? "").toLowerCase()] ?? -1;
}

async function initLibrary() {
    if (!requireSteamLogin()) return;

    const achievementsLink = document.getElementById("achievements-link");
    if (achievementsLink) {
        achievementsLink.href = "/achievements.html";
    }
    document.getElementById("library-subtitle").textContent = "Your saved progress";
    setStatus("Loading library…");

    try {
        const progressList = await fetchJson("/api/games");
        const list = document.getElementById("game-list");
        const tierFilter = document.getElementById("tier-filter");
        const tierSort = document.getElementById("tier-sort");
        const emptyState = document.getElementById("empty-state");

        const renderLibrary = () => {
            let visibleProgress = progressList.filter(progress => {
                return tierFilter.value === "all"
                    || String(progress.tier ?? "").toLowerCase() === tierFilter.value;
            });

            if (tierSort.value !== "default") {
                const direction = tierSort.value === "asc" ? 1 : -1;
                visibleProgress = visibleProgress
                    .map((progress, index) => ({ progress, index }))
                    .sort((a, b) => direction * (getTierRank(a.progress.tier) - getTierRank(b.progress.tier))
                        || a.index - b.index)
                    .map(item => item.progress);
            }

            list.replaceChildren(...visibleProgress.map(buildGameCard));
            document.getElementById("library-subtitle").textContent =
                `${visibleProgress.length} of ${progressList.length} games in your library`;
            emptyState.classList.toggle("hidden", visibleProgress.length > 0);

            const isFilteredEmpty = progressList.length > 0 && visibleProgress.length === 0;
            document.getElementById("empty-title").textContent = isFilteredEmpty
                ? "No games with this tier"
                : "Your library is empty";
            document.getElementById("empty-message").textContent = isFilteredEmpty
                ? "Try selecting a different tier or showing all games."
                : "Return to your profile or check whether your library is available on Steam.";
        };

        tierFilter.addEventListener("change", renderLibrary);
        tierSort.addEventListener("change", renderLibrary);
        renderLibrary();
        setStatus("");
    } catch (error) {
        showRequestError("Failed to load library", error);
    }
}

function buildAchievement(achievement) {
    const row = document.createElement("article");
    row.className = `achievement-row${achievement.achieved ? "" : " locked"}`;
    const iconUrl = achievement.iconUrl;
    if (iconUrl) {
        const image = document.createElement("img");
        image.className = "achievement-icon";
        image.src = iconUrl;
        image.alt = "";
        image.loading = "lazy";
        image.onerror = () => {
            const placeholder = document.createElement("div");
            placeholder.className = "achievement-placeholder";
            placeholder.textContent = "★";
            image.replaceWith(placeholder);
        };
        row.append(image);
    } else {
        const placeholder = document.createElement("div");
        placeholder.className = "achievement-placeholder";
        placeholder.textContent = "★";
        row.append(placeholder);
    }

    const copy = document.createElement("div");
    copy.className = "achievement-copy";
    const title = document.createElement("h3");
    title.textContent = safeText(achievement.name, safeText(achievement.apiname, "Achievement"));
    const description = document.createElement("p");
    description.textContent = safeText(achievement.description, "No description available");
    copy.append(title, description);
    const state = document.createElement("span");
    state.className = "achievement-state";
    state.textContent = achievement.achieved ? "UNLOCKED" : "LOCKED";
    row.append(copy, state);
    return row;
}

async function initGame() {
    const params = new URLSearchParams(window.location.search);
    const appId = params.get("appId");
    if (!requireSteamLogin()) return;
    if (!appId) {
        setStatus("Could not identify the game. Return to your library and open the game from there.", true);
        return;
    }
    document.getElementById("back-to-library").href = "/library.html";
    document.getElementById("game-library-link").href = "/library.html";
    document.getElementById("game-achievements-link").href = "/achievements.html";
    setStatus("Loading game progress…");

    try {
        const progress = await fetchJson(`/api/games/achievements/${encodeURIComponent(appId)}`);
        const game = progress.game || {};
        document.title = `${safeText(game.name, "Game Progress")} — Achievement Tracker`;
        document.getElementById("game-name").textContent = safeText(game.name, "Unknown game");
        document.getElementById("game-app-id").textContent = `App ID: ${safeText(game.appId, appId)}`;
        document.getElementById("game-playtime").textContent = formatPlaytime(progress.playtimeForever);
        document.getElementById("game-tier").textContent = safeText(progress.tier, "none");

        const achievements = Array.isArray(progress.achievements) ? progress.achievements : [];
        const unlocked = achievements.filter(achievement => achievement.achieved).length;
        document.getElementById("achievement-count").textContent = `${unlocked} / ${achievements.length}`;
        document.getElementById("achievement-total").textContent = `${achievements.length} total`;
        const list = document.getElementById("achievement-list");
        const unlockedOnly = document.getElementById("unlocked-only");
        const noAchievements = document.getElementById("no-achievements");
        const noMatchingAchievements = document.getElementById("no-matching-achievements");
        const renderAchievements = () => {
            const visibleAchievements = unlockedOnly.checked
                ? achievements.filter(achievement => achievement.achieved)
                : achievements;
            list.replaceChildren(...visibleAchievements.map(buildAchievement));
            noAchievements.classList.toggle("hidden", achievements.length > 0);
            noMatchingAchievements.classList.toggle("hidden", !unlockedOnly.checked || visibleAchievements.length > 0 || achievements.length === 0);
        };
        unlockedOnly.addEventListener("change", renderAchievements);
        renderAchievements();

        const imageUrls = gameArtworkUrls(game, "hero");
        if (imageUrls.length > 0) {
            const image = document.getElementById("game-art");
            image.hidden = false;
            loadImageWithFallbacks(image, imageUrls, () => {
                image.hidden = true;
                document.getElementById("game-art-placeholder").classList.remove("hidden");
            });
            document.getElementById("game-art-placeholder").classList.add("hidden");
        }

        document.getElementById("game-detail").classList.remove("hidden");
        setStatus("");
    } catch (error) {
        showRequestError("Failed to load progress", error);
    }
}

async function initAchievements() {
    if (!requireSteamLogin()) return;

    document.getElementById("achievements-library-link").href = "/library.html";
    document.getElementById("empty-library-link").href = "/library.html";
    document.getElementById("achievements-subtitle").textContent = "Your unlocked achievements";
    setStatus("Loading achievements…");

    try {
        const result = await fetchJson("/api/achievements");
        const achievements = Array.isArray(result.achieves) ? result.achieves : [];
        const list = document.getElementById("achievement-list");
        list.replaceChildren(...achievements.map(buildAchievement));
        document.getElementById("achievements-subtitle").textContent = `${achievements.length} unlocked achievements`;
        document.getElementById("no-achievements").classList.toggle("hidden", achievements.length > 0);
        setStatus("");
    } catch (error) {
        showRequestError("Failed to load achievements", error);
    }
}

const page = document.body.dataset.page;
if (page === "profile") initProfile();
if (page === "library") initLibrary();
if (page === "game") initGame();
if (page === "achievements") initAchievements();
