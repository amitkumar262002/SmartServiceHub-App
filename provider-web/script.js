function navigateTo(screenId) {
    const screens = document.querySelectorAll('.screen');
    screens.forEach(screen => screen.classList.add('hidden'));

    const selectedScreen = document.getElementById(screenId + '-screen');
    if (selectedScreen) {
        selectedScreen.classList.remove('hidden');
    }
}

function acceptTask(taskName) {
    const btn = event.target;
    const originalText = btn.innerHTML;
    btn.innerHTML = "LINKING...";
    btn.disabled = true;
    btn.style.borderColor = "#FCD12A";
    btn.style.color = "#FCD12A";

    setTimeout(() => {
        btn.innerHTML = "TASK SECURED";
        alert(`ACCESS GRANTED: You have secured the ${taskName} task. Navigate to coordinates immediately.`);
        // Remove ticket from list after accept
        setTimeout(() => {
            btn.closest('.job-ticket').style.opacity = '0.3';
            btn.closest('.job-ticket').style.pointerEvents = 'none';
        }, 1000);
    }, 1200);
}

document.addEventListener('DOMContentLoaded', () => {
    console.log("Operations Center Online...");

    // Attach event listeners to all accept buttons
    document.querySelectorAll('.btn-accept').forEach(btn => {
        const name = btn.closest('.job-ticket').querySelector('h4').innerText;
        btn.onclick = () => acceptTask(name);
    });
});
