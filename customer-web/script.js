function navigateTo(screenId) {
    const screens = document.querySelectorAll('.screen');
    screens.forEach(screen => screen.classList.add('hidden'));

    const selectedScreen = document.getElementById(screenId + '-screen');
    if (selectedScreen) {
        selectedScreen.classList.remove('hidden');
    }

    if (screenId === 'dashboard') {
        console.log("Nexus Core Initialized...");
        initGlowEffects();
    }
}

function initGlowEffects() {
    // Add any dynamic logic here
}

function executeOrder(serviceName) {
    const btn = event.target;
    btn.innerHTML = "INITIALIZING...";
    btn.style.borderColor = "#00FF41";
    btn.style.color = "#00FF41";

    setTimeout(() => {
        btn.innerHTML = "ORDER DEPLOYED";
        alert(`PROTOCOL ACCEPTED: ${serviceName} order has been broadcasted to the Nexus Network.`);
    }, 1500);
}

document.addEventListener('DOMContentLoaded', () => {
    // Attach event listeners to all execute buttons
    document.querySelectorAll('.btn-book').forEach(btn => {
        const name = btn.parentElement.querySelector('h3').innerText;
        btn.onclick = () => executeOrder(name);
    });
});
