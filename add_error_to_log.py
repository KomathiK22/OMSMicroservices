#!/usr/bin/env python3
"""
Error Log Helper Script
Quickly add new errors to the PROJECT_ERROR_LOG_AND_FIXES.md file
"""

import os
import re
from datetime import datetime
from typing import Optional

class ErrorLogger:
    def __init__(self, log_file_path: str = "PROJECT_ERROR_LOG_AND_FIXES.md"):
        self.log_file_path = log_file_path
        self.current_time = datetime.now().strftime("%Y-%m-%d %H:%M:%S")
    
    def get_next_error_number(self) -> int:
        """Get the next error number by reading the existing log"""
        if not os.path.exists(self.log_file_path):
            return 1
        
        with open(self.log_file_path, 'r', encoding='utf-8') as f:
            content = f.read()
        
        # Find all error numbers
        error_numbers = re.findall(r'### \*\*Error #(\d+):', content)
        if not error_numbers:
            return 1
        
        return max(int(num) for num in error_numbers) + 1
    
    def format_error_entry(self, 
                          error_num: int,
                          title: str,
                          component: str,
                          error_type: str,
                          error_message: str,
                          root_cause: str,
                          fix: str,
                          time_to_fix: str = "TBD",
                          status: str = "✅ FIXED") -> str:
        """Format a new error entry"""
        
        return f"""### **Error #{error_num:03d}: {title}**
**Date:** `{self.current_time}`  
**Component:** {component}  
**Error Type:** {error_type}  

**❌ Error Message:**
```bash
{error_message}
```

**🧠 Root Cause:**
{root_cause}

**✅ Working Fix:**
```bash
{fix}
```

**⏱️ Time to Fix:** {time_to_fix}  
**Status:** {status}  
**Prevention:** Double-check commands and file paths

---

"""
    
    def add_error(self, 
                  title: str,
                  component: str,
                  error_type: str,
                  error_message: str,
                  root_cause: str,
                  fix: str,
                  time_to_fix: str = "TBD",
                  status: str = "✅ FIXED"):
        """Add a new error to the log file"""
        
        error_num = self.get_next_error_number()
        
        # Read existing content
        with open(self.log_file_path, 'r', encoding='utf-8') as f:
            content = f.read()
        
        # Create new error entry
        new_error = self.format_error_entry(
            error_num, title, component, error_type, 
            error_message, root_cause, fix, time_to_fix, status
        )
        
        # Determine where to insert based on component
        if "Python AI Platform" in component:
            section_marker = "### **Error #002: [TO BE FILLED]**"
        elif "Product Service" in component or "Inventory Service" in component or "Order Service" in component:
            section_marker = "### **Error #003: [TO BE FILLED]**"
        elif "Database" in component:
            section_marker = "### **Error #004: [TO BE FILLED]**"
        elif "Integration" in component:
            section_marker = "### **Error #005: [TO BE FILLED]**"
        elif "Docker" in component or "Infrastructure" in component:
            section_marker = "### **Error #006: [TO BE FILLED]**"
        else:
            # Default to Python section
            section_marker = "### **Error #002: [TO BE FILLED]**"
        
        # Insert the new error before the placeholder
        content = content.replace(section_marker, new_error + section_marker)
        
        # Update the summary statistics
        content = self.update_statistics(content)
        
        # Write back to file
        with open(self.log_file_path, 'w', encoding='utf-8') as f:
            f.write(content)
        
        print(f"✅ Added Error #{error_num:03d}: {title}")
        print(f"📁 Component: {component}")
        print(f"📝 Log updated: {self.log_file_path}")
    
    def update_statistics(self, content: str) -> str:
        """Update the statistics in the header"""
        # Count total errors (excluding placeholders)
        error_count = len(re.findall(r'### \*\*Error #\d+:', content))
        placeholder_count = len(re.findall(r'### \*\*Error #\d+: \[TO BE FILLED\]', content))
        actual_errors = error_count - placeholder_count
        
        # Update last updated time
        content = re.sub(
            r'\*\*Last Updated:\*\* `[^`]*`',
            f'**Last Updated:** `{self.current_time}`',
            content
        )
        
        # Update total errors fixed
        content = re.sub(
            r'\*\*Total Errors Fixed:\*\* `\d+`',
            f'**Total Errors Fixed:** `{actual_errors}`',
            content
        )
        
        return content

def interactive_add_error():
    """Interactive mode to add errors"""
    print("🚨 ERROR LOGGER - Add New Error to Project Log")
    print("=" * 50)
    
    logger = ErrorLogger()
    
    # Get error details
    title = input("📝 Error Title (brief description): ")
    
    print("\n🏷️ Component Options:")
    print("1. Python AI Platform")
    print("2. Product Service (Spring Boot)")
    print("3. Inventory Service (Spring Boot)")
    print("4. Order Service (Spring Boot)")
    print("5. Database (MongoDB/PostgreSQL)")
    print("6. Integration (Cross-service)")
    print("7. Docker/Infrastructure")
    print("8. Other")
    
    component_choice = input("Select component (1-8): ")
    components = {
        "1": "Python AI Platform",
        "2": "Product Service (Spring Boot)",
        "3": "Inventory Service (Spring Boot)",
        "4": "Order Service (Spring Boot)",
        "5": "Database (MongoDB/PostgreSQL)",
        "6": "Integration (Cross-service)",
        "7": "Docker/Infrastructure",
        "8": "Other"
    }
    component = components.get(component_choice, "Other")
    
    print("\n🔧 Error Type Options:")
    print("1. Installation Error")
    print("2. Runtime Error")
    print("3. Configuration Error")
    print("4. Network Error")
    print("5. Database Error")
    print("6. Compilation Error")
    print("7. Other")
    
    error_type_choice = input("Select error type (1-7): ")
    error_types = {
        "1": "Installation Error",
        "2": "Runtime Error",
        "3": "Configuration Error",
        "4": "Network Error",
        "5": "Database Error",
        "6": "Compilation Error",
        "7": "Other"
    }
    error_type = error_types.get(error_type_choice, "Other")
    
    print("\n📋 Enter the following details:")
    error_message = input("❌ Error Message (copy-paste the exact error): ")
    root_cause = input("🧠 Root Cause (why this happened): ")
    fix = input("✅ Working Fix (exact commands that fixed it): ")
    time_to_fix = input("⏱️ Time to Fix (e.g., '5 minutes', '1 hour'): ") or "TBD"
    
    # Add the error
    logger.add_error(
        title=title,
        component=component,
        error_type=error_type,
        error_message=error_message,
        root_cause=root_cause,
        fix=fix,
        time_to_fix=time_to_fix
    )

def quick_add_error():
    """Quick add common errors"""
    print("🚀 QUICK ERROR TEMPLATES")
    print("=" * 30)
    
    templates = {
        "1": {
            "title": "pip install hanging",
            "component": "Python AI Platform",
            "error_type": "Installation Error",
            "error_message": "pip install -r requirements.txt\n# Process hangs and becomes unresponsive",
            "root_cause": "Too many packages being installed at once, causing memory issues",
            "fix": "pip install -r requirements_core.txt\npip install -r requirements_ml.txt\npip install -r requirements_heavy.txt",
            "time_to_fix": "10 minutes"
        },
        "2": {
            "title": "Maven compilation failed",
            "component": "Product Service (Spring Boot)",
            "error_type": "Compilation Error",
            "error_message": "mvn clean compile\n[ERROR] Failed to execute goal org.apache.maven.plugins:maven-compiler-plugin",
            "root_cause": "Dependencies not resolved or corrupted local repository",
            "fix": "mvn clean\nmvn dependency:resolve\nmvn compile",
            "time_to_fix": "5 minutes"
        },
        "3": {
            "title": "Database connection refused",
            "component": "Database (MongoDB/PostgreSQL)",
            "error_type": "Database Error",
            "error_message": "Connection refused: connect",
            "root_cause": "Database container not running or wrong port",
            "fix": "docker ps\ndocker restart mongodb-product\ndocker restart postgres-oms",
            "time_to_fix": "3 minutes"
        }
    }
    
    print("Available templates:")
    for key, template in templates.items():
        print(f"{key}. {template['title']} ({template['component']})")
    
    choice = input("\nSelect template (1-3) or 'c' for custom: ")
    
    if choice in templates:
        template = templates[choice]
        logger = ErrorLogger()
        logger.add_error(**template)
    elif choice.lower() == 'c':
        interactive_add_error()
    else:
        print("Invalid choice")

if __name__ == "__main__":
    import sys
    
    if len(sys.argv) > 1 and sys.argv[1] == "quick":
        quick_add_error()
    else:
        interactive_add_error()
