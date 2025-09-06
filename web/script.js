// Job Tracker Application
class JobTracker {
    constructor() {
        this.jobs = [];
        this.filteredJobs = [];
        this.currentFilter = '';
        this.currentSearch = '';
        this.editingJobId = null;
        this.deletingJobId = null;
        
        this.init();
    }
    
    init() {
        this.bindEvents();
        this.loadJobs();
        this.loadStats();
        this.initTheme();
    }
    
    initTheme() {
        // Load saved theme or default to light
        const savedTheme = localStorage.getItem('theme') || 'light';
        this.setTheme(savedTheme);
    }
    
    toggleTheme() {
        const currentTheme = document.documentElement.getAttribute('data-theme');
        const newTheme = currentTheme === 'dark' ? 'light' : 'dark';
        this.setTheme(newTheme);
        localStorage.setItem('theme', newTheme);
    }
    
    setTheme(theme) {
        document.documentElement.setAttribute('data-theme', theme);
        const themeIcon = document.getElementById('themeIcon');
        if (themeIcon) {
            themeIcon.className = theme === 'dark' ? 'fas fa-sun' : 'fas fa-moon';
        }
    }
    
    bindEvents() {
        // Search functionality
        document.getElementById('searchInput').addEventListener('input', (e) => {
            this.currentSearch = e.target.value;
            this.filterJobs();
        });
        
        // Filter functionality
        document.getElementById('statusFilter').addEventListener('change', (e) => {
            this.currentFilter = e.target.value;
            this.filterJobs();
        });
        
        // Sort functionality
        document.getElementById('sortSelect').addEventListener('change', (e) => {
            this.sortJobs(e.target.value);
        });
        
        // Theme toggle
        document.getElementById('themeToggle').addEventListener('click', () => {
            this.toggleTheme();
        });
        
        // Add job button
        document.getElementById('addJobBtn').addEventListener('click', () => {
            this.openModal();
        });
        
        document.getElementById('addFirstJobBtn').addEventListener('click', () => {
            this.openModal();
        });
        
        // Export button
        document.getElementById('exportBtn').addEventListener('click', () => {
            this.exportJobs();
        });
        
        // Modal events
        document.getElementById('closeModal').addEventListener('click', () => {
            this.closeModal();
        });
        
        document.getElementById('cancelBtn').addEventListener('click', () => {
            this.closeModal();
        });
        
        document.getElementById('closeDeleteModal').addEventListener('click', () => {
            this.closeDeleteModal();
        });
        
        document.getElementById('cancelDeleteBtn').addEventListener('click', () => {
            this.closeDeleteModal();
        });
        
        // Form submission
        document.getElementById('jobForm').addEventListener('submit', (e) => {
            e.preventDefault();
            this.saveJob();
        });
        
        // Delete confirmation
        document.getElementById('confirmDeleteBtn').addEventListener('click', () => {
            this.deleteJob();
        });
        
        // Close modals on outside click
        document.getElementById('jobModal').addEventListener('click', (e) => {
            if (e.target.id === 'jobModal') {
                this.closeModal();
            }
        });
        
        document.getElementById('deleteModal').addEventListener('click', (e) => {
            if (e.target.id === 'deleteModal') {
                this.closeDeleteModal();
            }
        });
    }
    
    async loadJobs() {
        try {
            this.showLoading(true);
            const response = await fetch('http://localhost:8000/jobs');
            if (!response.ok) throw new Error('Failed to load jobs');
            
            this.jobs = await response.json();
            this.filteredJobs = [...this.jobs];
            this.renderJobs();
            this.updateEmptyState();
        } catch (error) {
            console.error('Error loading jobs:', error);
            this.showError('Failed to load jobs. Please check if the server is running.');
        } finally {
            this.showLoading(false);
        }
    }
    
    async loadStats() {
        try {
            const response = await fetch('http://localhost:8000/jobs/stats');
            if (!response.ok) throw new Error('Failed to load stats');
            
            const stats = await response.json();
            this.updateStats(stats);
        } catch (error) {
            console.error('Error loading stats:', error);
        }
    }
    
    updateStats(stats) {
        document.getElementById('totalJobs').textContent = stats.total;
        document.getElementById('appliedJobs').textContent = stats.applied;
        document.getElementById('interviewJobs').textContent = stats.interview;
        document.getElementById('offerJobs').textContent = stats.offer;
        document.getElementById('rejectedJobs').textContent = stats.rejected;
    }
    
    filterJobs() {
        this.filteredJobs = this.jobs.filter(job => {
            const matchesSearch = !this.currentSearch || 
                job.company.toLowerCase().includes(this.currentSearch.toLowerCase()) ||
                job.role.toLowerCase().includes(this.currentSearch.toLowerCase()) ||
                job.status.toLowerCase().includes(this.currentSearch.toLowerCase()) ||
                (job.notes && job.notes.toLowerCase().includes(this.currentSearch.toLowerCase()));
            
            const matchesFilter = !this.currentFilter || job.status === this.currentFilter;
            
            return matchesSearch && matchesFilter;
        });
        
        this.renderJobs();
        this.updateEmptyState();
    }
    
    sortJobs(sortBy) {
        this.filteredJobs.sort((a, b) => {
            switch (sortBy) {
                case 'applied_date_desc':
                    return new Date(b.appliedDate || 0) - new Date(a.appliedDate || 0);
                case 'applied_date_asc':
                    return new Date(a.appliedDate || 0) - new Date(b.appliedDate || 0);
                case 'company_asc':
                    return a.company.localeCompare(b.company);
                case 'company_desc':
                    return b.company.localeCompare(a.company);
                default:
                    return 0;
            }
        });
        
        this.renderJobs();
    }
    
    renderJobs() {
        const jobsGrid = document.getElementById('jobsGrid');
        jobsGrid.innerHTML = '';
        
        this.filteredJobs.forEach(job => {
            const jobCard = this.createJobCard(job);
            jobsGrid.appendChild(jobCard);
        });
    }
    
    createJobCard(job) {
        const card = document.createElement('div');
        card.className = `job-card ${job.status.toLowerCase()}`;
        
        const appliedDate = job.appliedDate ? new Date(job.appliedDate).toLocaleDateString() : 'Not set';
        const interviewDate = job.interviewDate ? new Date(job.interviewDate).toLocaleDateString() : 'Not scheduled';
        
        card.innerHTML = `
            <div class="job-header">
                <div>
                    <div class="job-company">${this.escapeHtml(job.company)}</div>
                    <div class="job-role">${this.escapeHtml(job.role)}</div>
                </div>
                <div class="job-actions">
                    <button class="btn btn-sm btn-secondary" onclick="jobTracker.editJob(${job.id})" title="Edit">
                        <i class="fas fa-edit"></i>
                    </button>
                    <button class="btn btn-sm btn-danger" onclick="jobTracker.confirmDelete(${job.id})" title="Delete">
                        <i class="fas fa-trash"></i>
                    </button>
                </div>
            </div>
            <div class="job-status ${job.status.toLowerCase()}">${job.status}</div>
            <div class="job-dates">
                <div class="job-date">
                    <i class="fas fa-paper-plane"></i>
                    <span>Applied: ${appliedDate}</span>
                </div>
                <div class="job-date">
                    <i class="fas fa-calendar-alt"></i>
                    <span>Interview: ${interviewDate}</span>
                </div>
            </div>
            ${job.notes && job.notes.trim() && !job.notes.startsWith('{') ? `<div class="job-notes">${this.escapeHtml(job.notes)}</div>` : ''}
        `;
        
        return card;
    }
    
    updateEmptyState() {
        const emptyState = document.getElementById('emptyState');
        const jobsGrid = document.getElementById('jobsGrid');
        
        if (this.filteredJobs.length === 0) {
            emptyState.style.display = 'block';
            jobsGrid.style.display = 'none';
        } else {
            emptyState.style.display = 'none';
            jobsGrid.style.display = 'grid';
        }
    }
    
    openModal(job = null) {
        const modal = document.getElementById('jobModal');
        const form = document.getElementById('jobForm');
        const title = document.getElementById('modalTitle');
        
        if (job) {
            // Edit mode
            this.editingJobId = job.id;
            title.textContent = 'Edit Job';
            document.getElementById('jobId').value = job.id;
            document.getElementById('company').value = job.company;
            document.getElementById('role').value = job.role;
            document.getElementById('status').value = job.status;
            document.getElementById('appliedDate').value = job.appliedDate || '';
            document.getElementById('interviewDate').value = job.interviewDate || '';
            document.getElementById('notes').value = job.notes || '';
        } else {
            // Add mode
            this.editingJobId = null;
            title.textContent = 'Add New Job';
            form.reset();
            document.getElementById('jobId').value = '';
        }
        
        modal.classList.add('show');
        document.getElementById('company').focus();
    }
    
    closeModal() {
        const modal = document.getElementById('jobModal');
        modal.classList.remove('show');
        this.editingJobId = null;
    }
    
    openDeleteModal() {
        const modal = document.getElementById('deleteModal');
        modal.classList.add('show');
    }
    
    closeDeleteModal() {
        const modal = document.getElementById('deleteModal');
        modal.classList.remove('show');
        this.deletingJobId = null;
    }
    
    async saveJob() {
        const form = document.getElementById('jobForm');
        const formData = new FormData(form);
        
        const jobData = {
            company: formData.get('company').trim(),
            role: formData.get('role').trim(),
            status: formData.get('status'),
            appliedDate: formData.get('appliedDate') || null,
            interviewDate: formData.get('interviewDate') || null,
            notes: formData.get('notes').trim() || null
        };
        
        // Validation
        if (!jobData.company || !jobData.role || !jobData.status) {
            this.showError('Please fill in all required fields.');
            return;
        }
        
        try {
            this.showLoading(true);
            
            const url = this.editingJobId ? 'http://localhost:8000/jobs' : 'http://localhost:8000/jobs';
            const method = this.editingJobId ? 'PUT' : 'POST';
            
            if (this.editingJobId) {
                jobData.id = parseInt(this.editingJobId);
            }
            
            const response = await fetch(url, {
                method: method,
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify(jobData)
            });
            
            if (!response.ok) throw new Error('Failed to save job');
            
            this.closeModal();
            await this.loadJobs();
            await this.loadStats();
            this.showSuccess(this.editingJobId ? 'Job updated successfully!' : 'Job added successfully!');
            
        } catch (error) {
            console.error('Error saving job:', error);
            this.showError('Failed to save job. Please try again.');
        } finally {
            this.showLoading(false);
        }
    }
    
    editJob(jobId) {
        const job = this.jobs.find(j => j.id === jobId);
        if (job) {
            this.openModal(job);
        }
    }
    
    confirmDelete(jobId) {
        this.deletingJobId = jobId;
        this.openDeleteModal();
    }
    
    async deleteJob() {
        if (!this.deletingJobId) return;
        
        try {
            this.showLoading(true);
            
            const response = await fetch(`http://localhost:8000/jobs?id=${this.deletingJobId}`, {
                method: 'DELETE'
            });
            
            if (!response.ok) throw new Error('Failed to delete job');
            
            this.closeDeleteModal();
            await this.loadJobs();
            await this.loadStats();
            this.showSuccess('Job deleted successfully!');
            
        } catch (error) {
            console.error('Error deleting job:', error);
            this.showError('Failed to delete job. Please try again.');
        } finally {
            this.showLoading(false);
        }
    }
    
    async exportJobs() {
        try {
            this.showLoading(true);
            
            const response = await fetch('http://localhost:8000/jobs/export');
            if (!response.ok) throw new Error('Failed to export jobs');
            
            const blob = await response.blob();
            const url = window.URL.createObjectURL(blob);
            const a = document.createElement('a');
            a.href = url;
            a.download = `jobs-export-${new Date().toISOString().split('T')[0]}.csv`;
            document.body.appendChild(a);
            a.click();
            window.URL.revokeObjectURL(url);
            document.body.removeChild(a);
            
            this.showSuccess('Jobs exported successfully!');
            
        } catch (error) {
            console.error('Error exporting jobs:', error);
            this.showError('Failed to export jobs. Please try again.');
        } finally {
            this.showLoading(false);
        }
    }
    
    showLoading(show) {
        const spinner = document.getElementById('loadingSpinner');
        if (show) {
            spinner.classList.add('show');
        } else {
            spinner.classList.remove('show');
        }
    }
    
    showError(message) {
        this.showNotification(message, 'error');
    }
    
    showSuccess(message) {
        this.showNotification(message, 'success');
    }
    
    showNotification(message, type) {
        // Create notification element
        const notification = document.createElement('div');
        notification.className = `notification ${type}`;
        notification.style.cssText = `
            position: fixed;
            top: 20px;
            right: 20px;
            padding: 12px 20px;
            border-radius: 6px;
            color: white;
            font-weight: 500;
            z-index: 3000;
            animation: slideIn 0.3s ease;
            max-width: 300px;
            box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
        `;
        
        if (type === 'error') {
            notification.style.background = '#ef4444';
        } else {
            notification.style.background = '#10b981';
        }
        
        notification.textContent = message;
        document.body.appendChild(notification);
        
        // Auto remove after 3 seconds
        setTimeout(() => {
            notification.style.animation = 'slideOut 0.3s ease';
            setTimeout(() => {
                if (notification.parentNode) {
                    notification.parentNode.removeChild(notification);
                }
            }, 300);
        }, 3000);
    }
    
    escapeHtml(text) {
        const div = document.createElement('div');
        div.textContent = text;
        return div.innerHTML;
    }
}

// Add CSS for notifications
const style = document.createElement('style');
style.textContent = `
    @keyframes slideIn {
        from {
            transform: translateX(100%);
            opacity: 0;
        }
        to {
            transform: translateX(0);
            opacity: 1;
        }
    }
    
    @keyframes slideOut {
        from {
            transform: translateX(0);
            opacity: 1;
        }
        to {
            transform: translateX(100%);
            opacity: 0;
        }
    }
`;
document.head.appendChild(style);

// Initialize the application
let jobTracker;
document.addEventListener('DOMContentLoaded', () => {
    jobTracker = new JobTracker();
});
