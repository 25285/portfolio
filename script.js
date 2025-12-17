// ===== Custom Cursor Animation =====
const cursor = document.querySelector('.cursor');
let mouseX = 0, mouseY = 0;

document.addEventListener('mousemove', (e) => {
  mouseX = e.clientX;
  mouseY = e.clientY;
  cursor.style.left = mouseX + 'px';
  cursor.style.top = mouseY + 'px';
});

document.querySelectorAll('a, button, .project-card, .card').forEach(el => {
  el.addEventListener('mouseenter', () => cursor.classList.add('hover'));
  el.addEventListener('mouseleave', () => cursor.classList.remove('hover'));
});

// ===== FALLING STARS EFFECT =====
const starsContainer = document.getElementById('starsContainer');

function createStar() {
  const star = document.createElement('div');
  star.className = 'star';
  const x = Math.random() * window.innerWidth;
  const y = -10;
  const duration = 5 + Math.random() * 10;
  const delay = Math.random() * 2;

  star.style.left = x + 'px';
  star.style.top = y + 'px';
  star.style.animationDuration = duration + 's';
  star.style.animationDelay = delay + 's';
  star.style.opacity = Math.random() * 0.7 + 0.3;

  starsContainer.appendChild(star);

  setTimeout(() => {
    star.remove();
  }, (duration + delay) * 1000);
}

// Create stars periodically
setInterval(createStar, 300);

// ===== Navigation Active State =====
const navLinks = document.querySelectorAll('.nav-link');
const sections = document.querySelectorAll('.section');

function updateActiveNav() {
  let current = '';

  sections.forEach(section => {
    const sectionTop = section.offsetTop;
    if (pageYOffset >= sectionTop - 60) {
      current = section.getAttribute('id');
    }
  });

  navLinks.forEach(link => {
    link.classList.remove('active');
    if (link.getAttribute('href').slice(1) === current) {
      link.classList.add('active');
    }
  });
}

window.addEventListener('scroll', updateActiveNav);

// ===== Smooth Navigation =====
navLinks.forEach(link => {
  link.addEventListener('click', (e) => {
    e.preventDefault();
    const targetId = link.getAttribute('href');
    const targetSection = document.querySelector(targetId);
    if (targetSection) {
      targetSection.scrollIntoView({ behavior: 'smooth' });
    }
  });
});

// ===== Scroll Animations =====
const observerOptions = {
  threshold: 0.1,
  rootMargin: '0px 0px -100px 0px'
};

const observer = new IntersectionObserver((entries) => {
  entries.forEach(entry => {
    if (entry.isIntersecting) {
      entry.target.classList.add('visible');
    }
  });
}, observerOptions);

document.querySelectorAll('.animate-on-scroll').forEach(el => {
  observer.observe(el);
});

// ===== Typed Text Effect =====
const typedElement = document.querySelector('.typed-text');

if (typedElement) {
  const text = typedElement.textContent;
  typedElement.textContent = '';
  let index = 0;

  const typeInterval = setInterval(() => {
    if (index < text.length) {
      typedElement.textContent += text[index];
      index++;
    } else {
      clearInterval(typeInterval);
    }
  }, 50);
}

// ===== Skill Bars Animation =====
document.querySelectorAll('.skill-level').forEach(skillBar => {
  const width = skillBar.style.width;
  skillBar.style.width = '0';
  
  setTimeout(() => {
    skillBar.style.width = width;
  }, 100);
});

// ===== Project Cards Hover Effect =====
document.querySelectorAll('.project-card').forEach(card => {
  card.addEventListener('mouseenter', function() {
    this.style.transform = 'translateY(-8px) scale(1.02)';
  });

  card.addEventListener('mouseleave', function() {
    this.style.transform = 'translateY(0) scale(1)';
  });
});

// ===== Form Submission =====
document.querySelectorAll('.contact-form').forEach(form => {
  form.addEventListener('submit', (e) => {
    e.preventDefault();
    alert('Thank you for your message! I will get back to you soon.');
    form.reset();
  });
});

// ===== Console Log =====
console.log('✨ Portfolio with Advanced Effects loaded successfully!');
console.log('✨ Effects enabled: Custom Cursor, Falling Stars, Animations, Scroll Effects');