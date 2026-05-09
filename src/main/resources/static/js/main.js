// ===== Dark Mode =====
const darkModeToggle = document.getElementById('darkModeToggle');
const savedDark = localStorage.getItem('darkMode') === 'true';
if (savedDark) document.body.classList.add('dark');

if (darkModeToggle) {
  darkModeToggle.innerHTML = savedDark ? '<i class="fas fa-sun"></i>' : '<i class="fas fa-moon"></i>';
  darkModeToggle.addEventListener('click', () => {
    document.body.classList.toggle('dark');
    const isDark = document.body.classList.contains('dark');
    localStorage.setItem('darkMode', isDark);
    darkModeToggle.innerHTML = isDark ? '<i class="fas fa-sun"></i>' : '<i class="fas fa-moon"></i>';
  });
}

// ===== Sidebar Toggle =====
const sidebar = document.getElementById('sidebar');
const sidebarToggle = document.getElementById('sidebarToggle');
let overlay = document.querySelector('.overlay');
if (!overlay) {
  overlay = document.createElement('div');
  overlay.className = 'overlay';
  document.body.appendChild(overlay);
}
if (sidebarToggle) {
  sidebarToggle.addEventListener('click', () => {
    sidebar.classList.toggle('open');
    overlay.classList.toggle('show');
  });
}
overlay.addEventListener('click', () => {
  sidebar.classList.remove('open');
  overlay.classList.remove('show');
});

// ===== Alert Auto-dismiss =====
document.querySelectorAll('.alert-close').forEach(btn => {
  btn.addEventListener('click', () => btn.closest('.alert').remove());
});
setTimeout(() => {
  document.querySelectorAll('.alert').forEach(a => {
    a.style.transition = 'opacity .4s';
    a.style.opacity = '0';
    setTimeout(() => a.remove(), 400);
  });
}, 5000);

// ===== Date Picker (dd/MM/yyyy) =====
// Simple inline date picker using flatpickr-style approach with native input
document.querySelectorAll('.date-picker').forEach(input => {
  // Convert existing value from yyyy-MM-dd to dd/MM/yyyy if needed
  if (input.value && input.value.match(/^\d{4}-\d{2}-\d{2}$/)) {
    const [y, m, d] = input.value.split('-');
    input.value = `${d}/${m}/${y}`;
  }
  input.addEventListener('blur', () => {
    const val = input.value.trim();
    if (!val) return;
    // Accept dd/MM/yyyy
    if (val.match(/^\d{2}\/\d{2}\/\d{4}$/)) return;
    // Try to parse and reformat
    const parts = val.split(/[\/\-\.]/);
    if (parts.length === 3) {
      const [a, b, c] = parts;
      if (c.length === 4) input.value = `${a.padStart(2,'0')}/${b.padStart(2,'0')}/${c}`;
    }
  });
});

// ===== Transaction Type Toggle =====
const typeButtons = document.querySelectorAll('.type-btn');
const typeInput = document.getElementById('typeInput');
const categorySelect = document.getElementById('categorySelect');

const incomeCategories = ['SALARY','FREELANCE','INVESTMENT','BUSINESS','GIFT','OTHER_INCOME'];
const expenseCategories = ['FOOD','TRANSPORT','SHOPPING','ENTERTAINMENT','HEALTH','EDUCATION','UTILITIES','RENT','INSURANCE','TRAVEL','PERSONAL','OTHER_EXPENSE'];
const categoryLabels = {
  SALARY:'Salary',FREELANCE:'Freelance',INVESTMENT:'Investment',BUSINESS:'Business',GIFT:'Gift',OTHER_INCOME:'Other Income',
  FOOD:'Food & Dining',TRANSPORT:'Transport',SHOPPING:'Shopping',ENTERTAINMENT:'Entertainment',HEALTH:'Health & Medical',
  EDUCATION:'Education',UTILITIES:'Utilities',RENT:'Rent & Housing',INSURANCE:'Insurance',TRAVEL:'Travel',
  PERSONAL:'Personal Care',OTHER_EXPENSE:'Other Expense'
};

function updateCategories(type) {
  if (!categorySelect) return;
  const cats = type === 'INCOME' ? incomeCategories : expenseCategories;
  const current = categorySelect.value;
  categorySelect.innerHTML = '<option value="">Select category</option>';
  cats.forEach(c => {
    const opt = document.createElement('option');
    opt.value = c; opt.textContent = categoryLabels[c] || c;
    if (c === current) opt.selected = true;
    categorySelect.appendChild(opt);
  });
}

typeButtons.forEach(btn => {
  btn.addEventListener('click', () => {
    typeButtons.forEach(b => b.classList.remove('active'));
    btn.classList.add('active');
    if (typeInput) { typeInput.value = btn.dataset.type; updateCategories(btn.dataset.type); }
  });
});
if (typeInput && categorySelect) updateCategories(typeInput.value || 'EXPENSE');

// ===== Confirm Delete =====
document.querySelectorAll('.delete-form').forEach(form => {
  form.addEventListener('submit', e => {
    if (!confirm('Are you sure you want to delete this item?')) e.preventDefault();
  });
});

// ===== Voice Input =====
const voiceBtn = document.getElementById('voiceBtn');
const titleInput = document.getElementById('titleInput');
if (voiceBtn && 'webkitSpeechRecognition' in window) {
  const recognition = new webkitSpeechRecognition();
  recognition.lang = 'en-IN';
  recognition.onresult = e => {
    const transcript = e.results[0][0].transcript;
    if (titleInput) titleInput.value = transcript;
    voiceBtn.classList.remove('recording');
    voiceBtn.innerHTML = '<i class="fas fa-microphone"></i> Voice';
  };
  recognition.onend = () => { voiceBtn.classList.remove('recording'); };
  voiceBtn.addEventListener('click', () => {
    voiceBtn.classList.add('recording');
    voiceBtn.innerHTML = '<i class="fas fa-microphone-slash"></i> Listening...';
    recognition.start();
  });
} else if (voiceBtn) {
  voiceBtn.style.display = 'none';
}

// ===== Currency Formatting =====
function formatCurrency(value, symbol = '₹') {
  return symbol + new Intl.NumberFormat('en-IN', { maximumFractionDigits: 0 }).format(value);
}
