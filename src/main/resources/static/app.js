const STORAGE_KEY = "riskflow.session";

const state = {
    token: null,
    user: null,
    accounts: [],
    activeAccountId: null,
    trades: [],
    riskRule: null
};

const el = {
    authView: document.querySelector("#authView"),
    dashboardView: document.querySelector("#dashboardView"),
    loginForm: document.querySelector("#loginForm"),
    registerForm: document.querySelector("#registerForm"),
    accountForm: document.querySelector("#accountForm"),
    riskRuleForm: document.querySelector("#riskRuleForm"),
    riskCheckForm: document.querySelector("#riskCheckForm"),
    tradeForm: document.querySelector("#tradeForm"),
    reportForm: document.querySelector("#reportForm"),
    importForm: document.querySelector("#importForm"),
    closeTradeDialog: document.querySelector("#closeTradeDialog"),
    closeTradeForm: document.querySelector("#closeTradeForm"),
    accountSelect: document.querySelector("#accountSelect"),
    accountCards: document.querySelector("#accountCards"),
    tradeRows: document.querySelector("#tradeRows"),
    latestTrades: document.querySelector("#latestTrades"),
    reportList: document.querySelector("#reportList"),
    marketRates: document.querySelector("#marketRates"),
    statusFilter: document.querySelector("#statusFilter"),
    toast: document.querySelector("#toast")
};

function formatMoney(value, currency = "") {
    const number = Number(value || 0);
    return `${number.toLocaleString(undefined, {
        minimumFractionDigits: 2,
        maximumFractionDigits: 4
    })}${currency ? ` ${currency}` : ""}`;
}

function formatDateTime(value) {
    if (!value) {
        return "";
    }
    return new Date(value).toLocaleString();
}

function escapeHtml(value) {
    return String(value ?? "").replace(/[&<>"']/g, character => ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        "\"": "&quot;",
        "'": "&#39;"
    }[character]));
}

function nowLocalDateTime() {
    const date = new Date();
    date.setMinutes(date.getMinutes() - date.getTimezoneOffset());
    return date.toISOString().slice(0, 19);
}

function showToast(message) {
    el.toast.textContent = message;
    el.toast.classList.add("show");
    window.setTimeout(() => el.toast.classList.remove("show"), 3200);
}

function readSession() {
    try {
        const session = JSON.parse(localStorage.getItem(STORAGE_KEY));
        if (session?.token && session?.user) {
            state.token = session.token;
            state.user = session.user;
        }
    } catch {
        localStorage.removeItem(STORAGE_KEY);
    }
}

function saveSession(authResponse) {
    state.token = authResponse.token;
    state.user = {
        id: authResponse.userId,
        email: authResponse.email,
        role: authResponse.role
    };
    localStorage.setItem(STORAGE_KEY, JSON.stringify({
        token: state.token,
        user: state.user
    }));
}

function clearSession() {
    state.token = null;
    state.user = null;
    state.accounts = [];
    state.activeAccountId = null;
    localStorage.removeItem(STORAGE_KEY);
}

async function api(path, options = {}) {
    const headers = new Headers(options.headers || {});
    if (!(options.body instanceof FormData)) {
        headers.set("Content-Type", "application/json");
    }
    if (state.token) {
        headers.set("Authorization", `Bearer ${state.token}`);
    }

    const response = await fetch(path, {
        ...options,
        headers
    });

    const contentType = response.headers.get("content-type") || "";
    const payload = contentType.includes("application/json")
        ? await response.json()
        : await response.text();

    if (!response.ok) {
        const message = payload?.error || payload?.message || response.statusText;
        throw new Error(message);
    }

    return payload;
}

function formJson(form) {
    return Object.fromEntries(new FormData(form).entries());
}

function numeric(value) {
    return value === "" || value === null || value === undefined
        ? null
        : Number(value);
}

function showDashboard() {
    el.authView.classList.add("hidden");
    el.dashboardView.classList.remove("hidden");
    document.querySelector("#sessionLabel").textContent = state.user.email;
}

function showAuth() {
    el.dashboardView.classList.add("hidden");
    el.authView.classList.remove("hidden");
    document.querySelector("#sessionLabel").textContent = "Not signed in";
}

function activeAccount() {
    return state.accounts.find(account => String(account.id) === String(state.activeAccountId));
}

async function login(email, password) {
    const auth = await api("/api/auth/login", {
        method: "POST",
        body: JSON.stringify({ email, password })
    });
    saveSession(auth);
    showDashboard();
    await refreshAll();
}

async function register(email, password) {
    await api("/api/auth/register", {
        method: "POST",
        body: JSON.stringify({ email, password })
    });
    await login(email, password);
}

async function loadAccounts() {
    state.accounts = await api(`/api/accounts?userId=${state.user.id}`);
    if (!state.activeAccountId && state.accounts.length) {
        state.activeAccountId = state.accounts[0].id;
    }
    if (!state.accounts.some(account => account.id === state.activeAccountId)) {
        state.activeAccountId = state.accounts[0]?.id || null;
    }
    renderAccounts();
}

function renderAccounts() {
    el.accountSelect.innerHTML = state.accounts.length
        ? state.accounts.map(account => `
            <option value="${account.id}">
                ${escapeHtml(account.name)} · ${escapeHtml(account.currency)}
            </option>
        `).join("")
        : `<option value="">No accounts</option>`;
    if (state.activeAccountId) {
        el.accountSelect.value = state.activeAccountId;
    }

    el.accountCards.innerHTML = state.accounts.length
        ? state.accounts.map(account => `
            <button class="account-card ${String(account.id) === String(state.activeAccountId) ? "active" : ""}" data-account-id="${account.id}" type="button">
                <span>${escapeHtml(account.currency)}</span>
                <strong>${escapeHtml(account.name)}</strong>
                <span>${escapeHtml(formatMoney(account.balance, account.currency))}</span>
            </button>
        `).join("")
        : `<div class="compact-item"><strong>No accounts yet</strong><small>Create the first trading account.</small></div>`;

    const account = activeAccount();
    document.querySelector("#metricBalance").textContent = account
        ? formatMoney(account.balance)
        : "0.00";
    document.querySelector("#metricCurrency").textContent = account
        ? account.currency
        : "No account";
}

async function loadRiskRule() {
    try {
        state.riskRule = await api(`/api/risk/rules?userId=${state.user.id}`);
    } catch {
        state.riskRule = null;
    }
    renderRiskRule();
}

function renderRiskRule() {
    const snapshot = document.querySelector("#ruleSnapshot");
    const maxRiskPercent = state.riskRule?.maxRiskPercent || 0;
    const maxDailyLoss = state.riskRule?.maxDailyLoss || 0;
    const maxOpenTrades = state.riskRule?.maxOpenTrades || 0;

    document.querySelector("#metricRiskLimit").textContent = `${Number(maxRiskPercent).toFixed(2)}%`;
    document.querySelector("#metricDailyLossLimit").textContent = maxDailyLoss
        ? `Limit ${formatMoney(maxDailyLoss)}`
        : "Limit not set";

    snapshot.innerHTML = state.riskRule
        ? `
            <div class="rule-box"><span>Max risk percent</span><strong>${Number(maxRiskPercent).toFixed(2)}%</strong></div>
            <div class="rule-box"><span>Max daily loss</span><strong>${formatMoney(maxDailyLoss)}</strong></div>
            <div class="rule-box"><span>Max open trades</span><strong>${maxOpenTrades}</strong></div>
        `
        : `<div class="compact-item"><strong>No risk rules yet</strong><small>Save a rule set to activate checks.</small></div>`;

    if (state.riskRule) {
        el.riskRuleForm.maxRiskPercent.value = maxRiskPercent;
        el.riskRuleForm.maxDailyLoss.value = maxDailyLoss;
        el.riskRuleForm.maxOpenTrades.value = maxOpenTrades;
    }
}

async function loadTrades() {
    if (!state.activeAccountId) {
        state.trades = [];
        renderTrades({ totalElements: 0 });
        return;
    }

    const params = new URLSearchParams({
        page: "0",
        size: "10",
        sortBy: "openedAt",
        direction: "desc"
    });
    if (el.statusFilter.value) {
        params.set("status", el.statusFilter.value);
    }

    const page = await api(`/api/trades/account/${state.activeAccountId}?${params}`);
    state.trades = page.content || [];
    renderTrades(page);
}

function renderTrades(page) {
    const rows = state.trades.map(trade => {
        const profitClass = Number(trade.profitLoss || 0) > 0
            ? "profit"
            : Number(trade.profitLoss || 0) < 0
                ? "loss"
                : "flat";
        return `
            <tr>
                <td>${escapeHtml(trade.symbol)}</td>
                <td>${escapeHtml(trade.tradeType)}</td>
                <td><span class="badge ${trade.status === "OPEN" ? "neutral" : "good"}">${escapeHtml(trade.status)}</span></td>
                <td>${escapeHtml(trade.entryPrice)}</td>
                <td>${escapeHtml(trade.exitPrice ?? "")}</td>
                <td>${escapeHtml(trade.quantity)}</td>
                <td class="${profitClass}">${escapeHtml(trade.profitLoss ?? "")}</td>
                <td>${trade.status === "OPEN" ? `<button class="row-button" data-close-trade="${trade.id}" type="button">Close</button>` : ""}</td>
            </tr>
        `;
    }).join("");

    el.tradeRows.innerHTML = rows || `<tr><td colspan="8">No trades for this account.</td></tr>`;
    document.querySelector("#metricOpenTrades").textContent = state.trades
        .filter(trade => trade.status === "OPEN")
        .length;

    el.latestTrades.innerHTML = state.trades.slice(0, 4).map(trade => `
        <div class="compact-item">
            <strong>${escapeHtml(trade.symbol)} · ${escapeHtml(trade.tradeType)}</strong>
            <small>${escapeHtml(trade.status)} · ${escapeHtml(formatDateTime(trade.openedAt))}</small>
        </div>
    `).join("") || `<div class="compact-item"><strong>No trades loaded</strong><small>${page.totalElements || 0} total trades</small></div>`;
}

async function runRiskCheck(riskAmount) {
    if (!state.activeAccountId) {
        throw new Error("Create or select an account first");
    }
    const result = await api("/api/risk/check", {
        method: "POST",
        body: JSON.stringify({
            accountId: state.activeAccountId,
            riskAmount
        })
    });
    const badge = document.querySelector("#riskBadge");
    const reasons = document.querySelector("#riskReasons");

    badge.textContent = result.allowed ? "Allowed" : "Blocked";
    badge.className = `badge ${result.allowed ? "good" : "bad"}`;
    document.querySelector("#metricDailyLoss").textContent = formatMoney(result.currentDailyLoss);
    reasons.innerHTML = result.reasons?.length
        ? result.reasons.map(reason => `<li>${escapeHtml(reason)}</li>`).join("")
        : `<li>No rule violations for this amount.</li>`;
}

async function loadReports() {
    try {
        const reports = await api(`/api/reports?userId=${state.user.id}`);
        el.reportList.innerHTML = reports.length
            ? reports.map(report => `
                <div class="compact-item">
                    <strong>${escapeHtml(report.period)} · ${escapeHtml(report.status)}</strong>
                    <small>${report.totalTrades ?? 0} trades · ${escapeHtml(formatMoney(report.totalProfitLoss || 0))}</small>
                </div>
            `).join("")
            : `<div class="compact-item"><strong>No reports yet</strong><small>Generate a monthly report.</small></div>`;
    } catch (error) {
        el.reportList.innerHTML = `<div class="compact-item"><strong>Reports unavailable</strong><small>${escapeHtml(error.message)}</small></div>`;
    }
}

async function loadMarketRates(refresh = false) {
    const pairs = ["USD-UZS", "EUR-USD"];
    const cards = [];
    for (const pair of pairs) {
        try {
            const rate = await api(`/api/market/rates/${pair}?refresh=${refresh}`);
            cards.push(`
                <div class="market-card">
                    <span>${escapeHtml(rate.baseCurrency)} to ${escapeHtml(rate.quoteCurrency)}</span>
                    <strong>${Number(rate.rate).toLocaleString(undefined, { maximumFractionDigits: 6 })}</strong>
                    <span>${escapeHtml(formatDateTime(rate.fetchedAt))}</span>
                </div>
            `);
        } catch (error) {
            cards.push(`
                <div class="market-card">
                    <span>${escapeHtml(pair)}</span>
                    <strong>Unavailable</strong>
                    <span>${escapeHtml(error.message)}</span>
                </div>
            `);
        }
    }
    el.marketRates.innerHTML = cards.join("");
}

async function refreshAll() {
    if (!state.token) {
        showAuth();
        return;
    }
    showDashboard();
    await loadAccounts();
    await Promise.all([
        loadRiskRule(),
        loadTrades(),
        loadReports(),
        loadMarketRates(false)
    ]);
}

document.querySelectorAll("[data-auth-tab]").forEach(button => {
    button.addEventListener("click", () => {
        document.querySelectorAll("[data-auth-tab]").forEach(tab => tab.classList.remove("active"));
        button.classList.add("active");
        el.loginForm.classList.toggle("hidden", button.dataset.authTab !== "login");
        el.registerForm.classList.toggle("hidden", button.dataset.authTab !== "register");
    });
});

document.querySelectorAll(".nav-item").forEach(item => {
    item.addEventListener("click", event => {
        event.preventDefault();
        document.querySelectorAll(".nav-item").forEach(nav => nav.classList.remove("active"));
        item.classList.add("active");
        document.querySelectorAll(".section").forEach(section => section.classList.remove("active"));
        document.querySelector(`#${item.dataset.section}Section`).classList.add("active");
    });
});

el.loginForm.addEventListener("submit", async event => {
    event.preventDefault();
    const data = formJson(el.loginForm);
    try {
        await login(data.email, data.password);
        showToast("Signed in");
    } catch (error) {
        showToast(error.message);
    }
});

el.registerForm.addEventListener("submit", async event => {
    event.preventDefault();
    const data = formJson(el.registerForm);
    try {
        await register(data.email, data.password);
        showToast("Account created");
    } catch (error) {
        showToast(error.message);
    }
});

el.accountForm.addEventListener("submit", async event => {
    event.preventDefault();
    const data = formJson(el.accountForm);
    try {
        const account = await api("/api/accounts", {
            method: "POST",
            body: JSON.stringify({
                userId: state.user.id,
                name: data.name,
                balance: numeric(data.balance),
                currency: data.currency
            })
        });
        state.activeAccountId = account.id;
        el.accountForm.reset();
        await refreshAll();
        showToast("Account created");
    } catch (error) {
        showToast(error.message);
    }
});

el.accountSelect.addEventListener("change", async () => {
    state.activeAccountId = Number(el.accountSelect.value);
    renderAccounts();
    await loadTrades();
});

el.accountCards.addEventListener("click", async event => {
    const card = event.target.closest("[data-account-id]");
    if (!card) {
        return;
    }
    state.activeAccountId = Number(card.dataset.accountId);
    renderAccounts();
    await loadTrades();
});

el.riskRuleForm.addEventListener("submit", async event => {
    event.preventDefault();
    const data = formJson(el.riskRuleForm);
    try {
        state.riskRule = await api("/api/risk/rules", {
            method: "PUT",
            body: JSON.stringify({
                userId: state.user.id,
                maxRiskPercent: numeric(data.maxRiskPercent),
                maxDailyLoss: numeric(data.maxDailyLoss),
                maxOpenTrades: numeric(data.maxOpenTrades)
            })
        });
        renderRiskRule();
        showToast("Risk rules saved");
    } catch (error) {
        showToast(error.message);
    }
});

el.riskCheckForm.addEventListener("submit", async event => {
    event.preventDefault();
    const data = formJson(el.riskCheckForm);
    try {
        await runRiskCheck(numeric(data.riskAmount));
    } catch (error) {
        showToast(error.message);
    }
});

el.statusFilter.addEventListener("change", loadTrades);

el.tradeForm.addEventListener("submit", async event => {
    event.preventDefault();
    const data = formJson(el.tradeForm);
    if (!state.activeAccountId) {
        showToast("Create or select an account first");
        return;
    }

    const closed = data.status === "CLOSED";
    try {
        await api("/api/trades", {
            method: "POST",
            body: JSON.stringify({
                accountId: state.activeAccountId,
                symbol: data.symbol,
                tradeType: data.tradeType,
                entryPrice: numeric(data.entryPrice),
                exitPrice: closed ? numeric(data.exitPrice) : null,
                quantity: numeric(data.quantity),
                riskAmount: numeric(data.riskAmount),
                status: data.status,
                openedAt: nowLocalDateTime(),
                closedAt: closed ? nowLocalDateTime() : null
            })
        });
        el.tradeForm.reset();
        await loadTrades();
        showToast("Trade added");
    } catch (error) {
        showToast(error.message);
    }
});

el.tradeRows.addEventListener("click", event => {
    const button = event.target.closest("[data-close-trade]");
    if (!button) {
        return;
    }
    el.closeTradeForm.tradeId.value = button.dataset.closeTrade;
    el.closeTradeDialog.showModal();
});

document.querySelector("#cancelCloseTrade").addEventListener("click", () => {
    el.closeTradeDialog.close();
});

el.closeTradeForm.addEventListener("submit", async event => {
    event.preventDefault();
    const data = formJson(el.closeTradeForm);
    try {
        await api(`/api/trades/${data.tradeId}/close`, {
            method: "PATCH",
            body: JSON.stringify({
                exitPrice: numeric(data.exitPrice),
                closedAt: nowLocalDateTime()
            })
        });
        el.closeTradeDialog.close();
        el.closeTradeForm.reset();
        await refreshAll();
        showToast("Trade closed");
    } catch (error) {
        showToast(error.message);
    }
});

el.reportForm.addEventListener("submit", async event => {
    event.preventDefault();
    const data = formJson(el.reportForm);
    try {
        await api("/api/reports/monthly", {
            method: "POST",
            body: JSON.stringify({
                userId: state.user.id,
                period: data.period
            })
        });
        await loadReports();
        showToast("Report generation started");
    } catch (error) {
        showToast(error.message);
    }
});

el.importForm.addEventListener("submit", async event => {
    event.preventDefault();
    if (!state.activeAccountId) {
        showToast("Create or select an account first");
        return;
    }
    const body = new FormData(el.importForm);
    body.set("accountId", state.activeAccountId);
    try {
        const result = await api("/api/import/trades/csv", {
            method: "POST",
            body
        });
        const errorItems = (result.errors || []).slice(0, 3).map(error => `
            <li>Row ${escapeHtml(error.rowNumber)}: ${escapeHtml(error.message)}</li>
        `).join("");
        document.querySelector("#importResult").innerHTML = `
            <div class="compact-item">
                <strong>${result.importedRows || 0} imported</strong>
                <small>${result.failedRows || 0} errors from ${result.totalRows || 0} rows</small>
                ${errorItems ? `<ul class="mini-errors">${errorItems}</ul>` : ""}
            </div>
        `;
        await loadTrades();
        showToast("CSV processed");
    } catch (error) {
        showToast(error.message);
    }
});

document.querySelector("#refreshButton").addEventListener("click", () => {
    refreshAll().then(() => showToast("Dashboard refreshed"));
});

document.querySelector("#marketRefreshButton").addEventListener("click", () => {
    loadMarketRates(true).then(() => showToast("Market rates refreshed"));
});

document.querySelector("#logoutButton").addEventListener("click", () => {
    clearSession();
    showAuth();
});

readSession();
if (state.token) {
    refreshAll().catch(error => {
        clearSession();
        showAuth();
        showToast(error.message);
    });
} else {
    showAuth();
}
