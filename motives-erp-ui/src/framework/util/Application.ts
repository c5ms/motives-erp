import type Menu from '@/framework/util/Menu.ts';
import { type App, type Component, type Reactive, reactive } from 'vue';
import { createRouter, createWebHashHistory, type Router, type RouteRecordRaw } from 'vue-router';
import type { ConfigProviderContext } from 'element-plus';
import useHtmlTitle from '@/framework/util/UseHtmlTitle.ts';

interface ApplicationConfig {
  menus: Menu[];
  noDevMenu?: boolean;
  useAuth?: boolean;
  routes?: RouteRecordRaw[];
  home: Component | Promise<Component>;
  notFound: Component | Promise<Component>;
}

export class Application {
  private readonly noDevMenu?: boolean;
  private readonly _menus: Array<Menu>;

  private readonly homePage: Component | Promise<Component>;
  private readonly notFoundPage: Component | Promise<Component>;
  private readonly routes: RouteRecordRaw[];

  public readonly useAuth: boolean;
  public readonly router: Router;

  constructor(config: ApplicationConfig) {
    this._menus = config.menus;
    this.noDevMenu = config.noDevMenu;
    this.useAuth = config.useAuth || false;
    this.homePage = config.home;
    this.notFoundPage = config.notFound;
    this.routes = config.routes || [];
    this.router = this.createRouter();
  }

  public install(app: App, options?: ConfigProviderContext) {
    app.use(this.router);
  }

  public checkPermission(permissions: string[]) {
    if (!this.useAuth) {
      return true;
    }
    if (permissions.includes('any')) {
      return true;
    }
    for (const menu of this._menus) {
      menu.children?.forEach(child => {
        child.isForbidden = child.permission ? permissions.indexOf(child.permission.code) < 0 : false;
      });
    }
  }

  public get menus(): Array<Menu> {
    return (
      this._menus
        // no dev function for prod
        .filter(menu => (this.noDevMenu ? !menu.isDeveloping : true))
        // no empty for prod
        .filter(menu => (this.noDevMenu ? menu.children && menu.children.length > 0 : true)) || []
    );
  }

  private createRouter() {
    const routes: RouteRecordRaw[] = [
      {
        path: '/',
        component: this.homePage,
        name: 'home',
        meta: {
          title: '首页',
        },
      },
      ...this.generateRoutesFromMenus(this.menus),
      ...this.routes,
      {
        path: '/:pathMatch(.*)*',
        component: this.notFoundPage,
      },
    ];

    const router = createRouter({
      history: createWebHashHistory(),
      routes,
    });

    const title = useHtmlTitle();

    router.afterEach((to, from, failure) => {
      title.set(to.meta['title'] as string);
    });

    return router;
  }

  private generateRoutesFromMenus(menus: Menu[]): RouteRecordRaw[] {
    const routes: RouteRecordRaw[] = [];

    const processMenu = (parent: Menu, menu: Menu) => {
      if (menu.name && menu.component) {
        routes.push({
          path: '/' + menu.name,
          name: menu.name,
          props: true,
          component: menu.component,
          meta: {
            menu: menu,
            group: parent.label,
            title: menu.label,
            icon: menu.icon,
          },
        });

        if (menu.detailPath && menu.detailComponent) {
          routes.push({
            path: menu.detailPath,
            name: menu.detailPath.replace('/', ''),
            props: true,
            component: menu.detailComponent,
            meta: {
              menu: menu,
              group: parent.label,
              title: menu.label + '详情',
              icon: menu.icon,
            },
          });
        }

        if (menu.children) {
          menu.children.forEach(child => processMenu(menu, child));
        }
      }
    };

    for (const group of menus) {
      if (group.children) {
        group.children.forEach(child => processMenu(group, child));
      }
    }

    return routes;
  }
}

const createApplication = (config: ApplicationConfig): Reactive<Application> => {
  const app = new Application(config);
  return reactive(app);
};

export { createApplication };
