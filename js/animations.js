/**
 * Global Animation & UI Controller
 */

document.addEventListener("DOMContentLoaded", () => {
    // Reveal body after styles are ready
    document.body.classList.add('dom-loaded');

    // Add Intersection Observer for scroll animations
    const observerOptions = {
        threshold: 0.1
    };

    const observer = new IntersectionObserver((entries) => {
        entries.forEach(entry => {
            if (entry.isIntersecting) {
                entry.target.classList.add('animate-slide-up');
                observer.unobserve(entry.target);
            }
        });
    }, observerOptions);

    // Apply to all sections or specific elements
    document.querySelectorAll('.section-padding, .card, .stat-card').forEach(el => {
        observer.observe(el);
    });

    // Ripple Effect for Buttons
    document.querySelectorAll('.btn-primary').forEach(button => {
        button.addEventListener('click', function (e) {
            let x = e.clientX - e.target.offsetLeft;
            let y = e.clientY - e.target.offsetTop;
            
            let ripple = document.createElement('span');
            ripple.style.left = x + 'px';
            ripple.style.top = y + 'px';
            ripple.classList.add('ripple-effect');
            this.appendChild(ripple);
            
            setTimeout(() => {
                ripple.remove();
            }, 600);
        });
    });
});

// Inline ripple styles
const rippleStyle = document.createElement('style');
rippleStyle.textContent = `
    .btn-primary { position: relative; overflow: hidden; }
    .ripple-effect {
        position: absolute;
        background: rgba(255, 255, 255, 0.3);
        transform: translate(-50%, -50%);
        pointer-events: none;
        border-radius: 50%;
        animation: ripple-animation 0.6s linear;
    }
    @keyframes ripple-animation {
        from { width: 0; height: 0; opacity: 0.5; }
        to { width: 500px; height: 500px; opacity: 0; }
    }
`;
document.head.appendChild(rippleStyle);
