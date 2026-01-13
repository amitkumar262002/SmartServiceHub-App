document.addEventListener('DOMContentLoaded', () => {
    const loginForm = document.getElementById('login-form');
    const loginScreen = document.getElementById('login-screen');
    const dashboardScreen = document.getElementById('dashboard-screen');
    const logoutBtn = document.getElementById('logout-btn');
    const performanceChart = document.getElementById('performance-chart');

    // Hardcoded Credentials
    const ADMIN_EMAIL = "admin@smartservicehub.com";
    const ADMIN_PASS = "Admin@123";

    // Handle Login
    loginForm.addEventListener('submit', (e) => {
        e.preventDefault();

        const emailInput = document.getElementById('email').value;
        const passInput = document.getElementById('password').value;
        const loginBtn = loginForm.querySelector('button');

        // Show loading state
        loginBtn.innerHTML = '<span>AUTHORIZING...</span><i class="fas fa-spinner fa-spin"></i>';
        loginBtn.disabled = true;

        setTimeout(() => {
            if (emailInput === ADMIN_EMAIL && passInput === ADMIN_PASS) {
                // Success
                loginScreen.classList.add('hidden');
                dashboardScreen.classList.remove('hidden');
                initDashboard();
            } else {
                // Fail
                alert("ACCESS DENIED: Invalid Security Credentials");
                loginBtn.innerHTML = '<span>AUTHORIZE LOGIN</span><i class="fas fa-arrow-right"></i>';
                loginBtn.disabled = false;
            }
        }, 1500);
    });

    // Handle Logout
    logoutBtn.addEventListener('click', () => {
        if (confirm("TERMINATE SESSION: Are you sure you want to logout?")) {
            location.reload();
        }
    });

    function initDashboard() {
        // Generate pseudo-random bars for the chart
        performanceChart.innerHTML = '';
        const barCounts = 15;

        for (let i = 0; i < barCounts; i++) {
            const h = Math.floor(Math.random() * 80) + 20;
            const bar = document.createElement('div');
            bar.className = 'bar';
            bar.style.height = '0%';
            performanceChart.appendChild(bar);

            // Animate after short delay
            setTimeout(() => {
                bar.style.height = h + '%';
            }, i * 100);
        }
    }

    // Nav Link Interactivity
    const navLinks = document.querySelectorAll('.nav-links li');
    navLinks.forEach(link => {
        link.addEventListener('click', () => {
            navLinks.forEach(l => l.classList.remove('active'));
            link.classList.add('active');
        });
    });
});
