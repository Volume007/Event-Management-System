document.addEventListener('DOMContentLoaded', () => {
    // Navbar Toggle
    const menuToggle = document.querySelector('.menu-toggle');
    const navLinks = document.querySelector('.nav-links');

    if (menuToggle) {
        menuToggle.addEventListener('click', () => {
            navLinks.classList.toggle('active');
        });
    }

    // Smooth Scrolling for Anchors
    document.querySelectorAll('a[href^="#"]').forEach(anchor => {
        anchor.addEventListener('click', function (e) {
            e.preventDefault();
            const target = document.querySelector(this.getAttribute('href'));
            if (target) {
                target.scrollIntoView({
                    behavior: 'smooth'
                });
                // Close mobile menu if open
                if (navLinks.classList.contains('active')) {
                    navLinks.classList.remove('active');
                }
            }
        });
    });

    // Scroll Reveal Animation
    const revealElements = document.querySelectorAll('.reveal');
    const revealOptions = {
        threshold: 0.15,
        rootMargin: "0px 0px -50px 0px"
    };

    const revealOnScroll = new IntersectionObserver(function (entries, revealOnScroll) {
        entries.forEach(entry => {
            if (entry.isIntersecting) {
                entry.target.classList.add('active');
                revealOnScroll.unobserve(entry.target);
            }
        });
    }, revealOptions);

    revealElements.forEach(el => {
        revealOnScroll.observe(el);
    });

    // Animated Counters
    const counters = document.querySelectorAll('.counter-number');
    if (counters.length > 0) {
        const speed = 200;
        const animateCounters = () => {
            counters.forEach(counter => {
                const updateCount = () => {
                    const target = +counter.getAttribute('data-target');
                    const count = +counter.innerText;
                    const inc = target / speed;
                    if (count < target) {
                        counter.innerText = Math.ceil(count + inc);
                        setTimeout(updateCount, 20);
                    } else {
                        counter.innerText = target;
                    }
                };
                updateCount();
            });
        }

        let counterSection = document.querySelector('.counters');
        if (counterSection) {
            new IntersectionObserver((entries, observer) => {
                if (entries[0].isIntersecting) {
                    animateCounters();
                    observer.disconnect();
                }
            }).observe(counterSection);
        }
    }

    // Gallery Filtering
    const filterBtns = document.querySelectorAll('.filter-btn');
    const galleryItems = document.querySelectorAll('.gallery-item');

    filterBtns.forEach(btn => {
        btn.addEventListener('click', () => {
            filterBtns.forEach(b => b.classList.remove('active'));
            btn.classList.add('active');

            const filterValue = btn.getAttribute('data-filter');

            galleryItems.forEach(item => {
                if (filterValue === 'all' || item.getAttribute('data-category') === filterValue) {
                    item.style.display = 'block';
                    setTimeout(() => {
                        item.style.opacity = '1';
                        item.style.transform = 'scale(1)';
                    }, 200);
                } else {
                    item.style.opacity = '0';
                    item.style.transform = 'scale(0.8)';
                    setTimeout(() => {
                        item.style.display = 'none';
                    }, 500);
                }
            });
        });
    });

    // --- Sliding Auth Logic (Double Slider) with Hash Support ---
    const signUpBtn = document.getElementById('signUp');
    const signInBtn = document.getElementById('signIn');
    const container = document.getElementById('container');

    if (signUpBtn && signInBtn && container) {
        // Toggle Buttons click handlers
        signUpBtn.addEventListener('click', () => {
            container.classList.add("right-panel-active");
            // Update URL without reload to maintain state on refresh
            history.replaceState(null, null, '#signup');
        });

        signInBtn.addEventListener('click', () => {
            container.classList.remove("right-panel-active");
            history.replaceState(null, null, ' ');
        });

        // Function to check URL hash and switch panels
        const checkHash = () => {
            if (window.location.hash === '#signup') {
                container.classList.add("right-panel-active");
            } else {
                container.classList.remove("right-panel-active");
            }
        };

        // Run on load
        checkHash();

        // Run on hash change (when clicking navbar links)
        window.addEventListener('hashchange', checkHash);
    }


    // Strict Name Validation (Real-time blocking of numbers)
    const nameInput = document.getElementById('signup-name');
    const nameError = document.getElementById('name-error');

    if (nameInput) {
        nameInput.addEventListener('input', function (e) {
            const regex = /[^a-zA-Z\s]/g;
            if (regex.test(this.value)) {
                this.value = this.value.replace(regex, '');
                // Show error message
                if (nameError) {
                    nameError.style.display = 'block';
                    // Shake animation
                    this.style.borderColor = 'red';
                    this.style.animation = 'shake 0.3s ease';
                    setTimeout(() => {
                        this.style.animation = '';
                        this.style.borderColor = '#eee';
                    }, 300);

                    setTimeout(() => {
                        nameError.style.display = 'none';
                    }, 2000);
                }
            }
        });
    }

    // --- Dynamic Authentication & Form Handling ---

    // CONFIG
    const API_BASE = "http://localhost:8080/api";

    // AUTH STATE
    const getAuthToken = () => localStorage.getItem('authToken');
    const setAuthToken = (token) => localStorage.setItem('authToken', token);
    const removeAuthToken = () => localStorage.removeItem('authToken');
    const isLoggedIn = () => !!getAuthToken();

    // UI UPDATES BASED ON AUTH
    const updateUIState = () => {
        const loginButtons = document.querySelectorAll('a[href*="login.html"]'); // Select login/signup links
        const isAuth = isLoggedIn();

        // Simple toggle for now: You can add more complex UI logic here
        // For example, changing "Login" to "Logout"
        loginButtons.forEach(btn => {
            if (isAuth) {
                // If on nav, change to Logout
                if (btn.classList.contains('btn-secondary')) {
                    btn.textContent = "Logout";
                    btn.href = "#";
                    btn.onclick = (e) => {
                        e.preventDefault();
                        doLogout();
                    }
                } else if (btn.classList.contains('btn-primary')) {
                    btn.style.display = 'none'; // Hide Sign Up
                }
            }
        });
    };

    // Call on load
    updateUIState();

    const doLogout = async () => {
        const token = getAuthToken();
        if (token) {
            try {
                await fetch(`${API_BASE}/logout`, {
                    method: 'POST',
                    headers: { 'Authorization': `Bearer ${token}` }
                });
            } catch (e) {
                console.error("Logout failed", e);
            }
        }
        removeAuthToken();
        alert("Logged out successfully.");
        window.location.reload();
    };


    // --- SPECIFIC FORM HANDLERS ---

    // 1. SIGNUP FORM
    const signupForm = document.getElementById('signupForm');
    if (signupForm) {
        signupForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            const formData = new URLSearchParams();
            formData.append('name', document.getElementById('signup-name').value);
            formData.append('email', document.getElementById('signup-email').value);
            formData.append('password', document.getElementById('signup-password').value);
            

            try {
                const res = await fetch(`${API_BASE}/signup`, {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
                    body: formData
                });
                const data = await res.json();

                if (data.status === 'success') {
                    alert('Registration Successful! Please Sign In.');
                    // Switch to sign in panel
                    document.getElementById('signIn').click();
                    signupForm.reset();
                } else {
                    alert('Error: ' + data.message);
                }
            } catch (err) {
                alert('Connection Error. Is backend running?');
            }
        });
    }

    // 2. SIGNIN FORM
    const signinForm = document.getElementById('signinForm');
    if (signinForm) {
        signinForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            const inputs = signinForm.querySelectorAll('input');
            const email = inputs[0].value;
            const password = inputs[1].value;

            const formData = new URLSearchParams();
            formData.append('email', email);
            formData.append('password', password);

            try {
                const res = await fetch(`${API_BASE}/login`, {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
                    body: formData
                });
                const data = await res.json();

                if (data.status === 'success' && data.token) {
                    setAuthToken(data.token);
                    alert('Login Successful!');
                    window.location.href = 'index.html';
                } else {
                    alert('Login Failed: ' + data.message);
                }
            } catch (err) {
                alert('Connection Error. Is backend running?');
            }
        });
    }

    // 3. BOOKING FORM (Index Page)
    // We identify it by the specific fields or ID if available. 
    // Since original HTML didn't have ID, we select by structure or assuming it's the only form on index.
    // However, index has a "subscription" form sometimes? No, typically just booking.
    // Let's use a robust selector: Form inside #booking section
    const bookingSection = document.getElementById('booking');
    if (bookingSection) {
        const bookingForm = bookingSection.querySelector('form');
        if (bookingForm) {
            bookingForm.addEventListener('submit', async (e) => {
                e.preventDefault();

                if (!isLoggedIn()) {
                    alert('You must be logged in to book an event!');
                    window.location.href = 'login.html';
                    return;
                }

                // Collect data
                const inputs = bookingForm.querySelectorAll('input, select');
                // Mapping structure: Assuming order or names. 
                // Best practice: Use name attributes. 
                // Since original HTML didn't use name attrs effectively, we map by index or type.
                // 0: Full Name (Ignore, backend uses User ID)
                // 1: Email (Ignore)
                // 2: Phone (Ignore)
                // 3: Event Type (Select)
                // 4: Event Date
                // 5: Budget
                const phone = inputs[2].value;
                const eventType = inputs[3].value;
                const eventDate = inputs[4].value;
                const budget = inputs[5].value;

                const formData = new URLSearchParams();
                formData.append('phone', phone);         
                formData.append('event_type', eventType);
                formData.append('event_date', eventDate);
                formData.append('budget', budget);


                try {
                    const res = await fetch(`${API_BASE}/book`, {
                        method: 'POST',
                        headers: {
                            'Content-Type': 'application/x-www-form-urlencoded',
                            'Authorization': `Bearer ${getAuthToken()}`
                        },
                        body: formData
                    });
                    const data = await res.json();

                    if (data.status === 'success') {
                        const successMsg = bookingForm.querySelector('.success-message');
                        if (successMsg) {
                            successMsg.style.display = 'block';
                            setTimeout(() => successMsg.style.display = 'none', 5000);
                        } else {
                            alert('Booking Successful!');
                        }
                        bookingForm.reset();
                    } else {
                        alert('Booking Failed: ' + data.message);
                    }
                } catch (err) {
                    alert('Connection Error.');
                }
            });
        }
    }

    // 4. CONTACT FORM (Contact Page)
    // Uniquely identified by textarea
    const contactForm = document.querySelector('form textarea')?.closest('form');
    if (contactForm) {
        contactForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            
            const name = contactForm.querySelector('[name="name"]').value;
const email = contactForm.querySelector('[name="email"]').value;
const subject = contactForm.querySelector('[name="subject"]').value;
const message = contactForm.querySelector('[name="message"]').value;


            const formData = new URLSearchParams();
            formData.append('name', name);
            formData.append('email', email);
             formData.append('subject', subject);
            formData.append('message', message);

            try {
                const res = await fetch(`${API_BASE}/contact`, {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
                    body: formData
                });
                const data = await res.json();

                if (data.status === 'success') {
                    const successMsg = contactForm.querySelector('.success-message');
                    if (successMsg) {
                        successMsg.style.display = 'block';
                        setTimeout(() => successMsg.style.display = 'none', 5000);
                    } else {
                        alert('Message Sent!');
                    }
                    contactForm.reset();
                } else {
                    alert('Error: ' + data.message);
                }
            } catch (err) {
                alert('Connection Error.');
            }
        });
    }
});
